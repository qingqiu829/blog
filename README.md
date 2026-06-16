# 清简博客(Blog)

基于 Spring Boot 3 的博客系统,实现用户注册登录、文章发布、评论互动、点赞、站内通知。技术栈：Spring MVC / 依赖注入 / 事务 / AOP / 拦截器、MySQL 索引与事务、Redis、RocketMQ等核心知识点。

## 技术栈

| 技术            | 版本  | 用途                                            |
| --------------- | ----- | ----------------------------------------------- |
| Spring Boot     | 3.2.x | 主框架                                          |
| MyBatis-Plus    | 3.5.x | ORM                                             |
| MySQL           | 8.0   | 主数据库                                        |
| Redis           | 7.x   | 文章缓存、登录 Token、点赞分布式锁、热门榜 ZSet |
| RocketMQ        | 5.2.x | 评论后异步通知作者                              |
| Redisson        | -     | 分布式锁                                        |
| Lombok / BCrypt | -     | 简化代码 / 密码加密                             |

## 功能特性

- **用户**:注册(用户名唯一、密码 BCrypt 加密)、登录(返回 Token,Redis 存储,有效期 7 天)、登出。
- **文章**:发布/编辑/删除(作者本人,管理员可删任意)、列表(按分类筛选、发布时间倒序)、详情(阅读数 +1)、热门榜(按阅读量 Top10,Redis ZSet 维护)。
- **评论**:发表(异步通知作者)、查看(时间正序)、删除(本人或管理员)。
- **点赞**:点赞/取消,每人每文一次(唯一键 + 分布式锁防并发)。
- **通知**:评论作者收到站内通知,列表倒序、支持一键全部已读。

## 项目结构

```
backend/src/main/java/com/guofan/
├── BlogApplication.java
├── common/         # Result 统一返回体、UserContext(ThreadLocal)、GlobalExceptionHandler
├── config/         # WebMvcConfig(拦截器注册)、JacksonConfig(Long→String)
├── intercepter/    # LoginInterceptor(严格鉴权)、OptionalAuthInterceptor(软鉴权)
├── aspect/         # AccessLogAspect 访问日志切面
└── module/         # user / article / comment / like / notification
                    #   每个模块: controller / service / mapper / entity / dto
```

## 快速开始

### 1. 启动依赖(MySQL / Redis / RocketMQ)

项目提供 `docker-compose.yml`(位于 `backend/src/main/resources/`),一键启动:

```bash
cd backend/src/main/resources
docker compose up -d
```

> RocketMQ 在 Docker 中运行时,`broker.conf` 已配置 `brokerIP1=127.0.0.1`(宿主机可达),broker JVM 加了 `-XX:-UseContainerSupport`(规避部分 JDK 在 cgroup v2 下的兼容问题)。

### 2. 初始化数据库

执行建表脚本(`backend/src/main/resources/init.sql`)创建 `blog` 库及各表。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认端口 `8080`。配置见 `application.yml`(数据源、Redis、RocketMQ name-server 等)。

## 数据库设计

| 表           | 说明                                                  | 关键索引                          |
| ------------ | ----------------------------------------------------- | --------------------------------- |
| user         | 用户                                                  | username 唯一                     |
| article      | 文章(含 view_count / like_count / comment_count 计数) | (status, created_time)、author_id |
| comment      | 评论                                                  | article_id                        |
| article_like | 点赞明细(谁赞了哪篇)                                  | (article_id, user_id) 唯一键      |
| notification | 站内通知                                              | user_id                           |

## 核心实现要点

- **登录态:**登录生成 UUID Token,`login:token:{token} -> userId` 存 Redis(TTL 7 天);请求头 `Authorization: <token>`(裸 token,无 Bearer);登出删 key。
- **双拦截器:**软鉴权拦截器(`/api/**`,有 token 就填充 UserContext,无也放行)+ 严格拦截器(仅写接口白名单,无 token 返回 401)。游客可读、登录用户在公开接口也能被识别(用于计算 `liked`)。
- **缓存(Cache Aside)**:文章详情缓存 `article:detail:{id}` 10 分钟;写操作主动失效缓存。
- **分布式锁:**点赞用 Redisson 锁 `lock:like:{articleId}:{userId}` 防并发重复。
- **异步通知:**发评论后经 RocketMQ(`comment-notify-topic`)解耦,消费者写通知。
- **事务:**多步写操作(评论+计数、点赞+计数、删文章连带清理)用 `@Transactional`。
- **AOP:**`@Around` 切 Controller,记录请求方法、URL、参数、当前用户、耗时。
- **全局异常:**`b` 兜底,未捕获异常统一转为标准返回体。

---

## 接口文档

### 通用约定

**所有接口统一返回体(`code` 为整型):**

```json
{ "code": 200, "message": "success", "data": {} }
```

| code | 含义                |
| ---- | ------------------- |
| 200  | 成功                |
| 400  | 参数错误            |
| 401  | 未登录或 Token 失效 |
| 403  | 无权限              |
| 500  | 服务器内部错误      |

- 需登录接口请求头携带 `Authorization: <token>`。
- 字段统一小驼峰命名;
- 大整型 ID 以字符串返回(Jackson `ToStringSerializer`),避免前端 JS 精度丢失。

### 接口清单

| 模块 | 方法   | 路径                                    | 登录 | 成功返回 data                            |
| ---- | ------ | --------------------------------------- | ---- | ---------------------------------------- |
| 用户 | POST   | `/api/user/register`                  | 否   | `{id, username}`                       |
| 用户 | POST   | `/api/user/login`                     | 否   | `{token, user}`                        |
| 用户 | POST   | `/api/user/logout`                    | 是   | `{}`                                   |
| 文章 | GET    | `/api/articles?category=`             | 否   | `{total, list, categories}`            |
| 文章 | GET    | `/api/articles/hot`                   | 否   | `[{rank, ...}]`                        |
| 文章 | GET    | `/api/articles/{id}`                  | 否   | 文章详情(含 status、liked)               |
| 文章 | POST   | `/api/articles/publish`               | 是   | `{id}`                                 |
| 文章 | PUT    | `/api/articles/{id}/update`           | 是   | `{id}`                                 |
| 文章 | DELETE | `/api/articles/{id}/delete`           | 是   | `{}`                                   |
| 评论 | GET    | `/api/articles/{id}/comments`         | 否   | `[评论对象]`                           |
| 评论 | POST   | `/api/articles/{id}/comments/publish` | 是   | `{id, userName, content, createdTime}` |
| 评论 | DELETE | `/api/articles/comments/{id}`         | 是   | `{}`                                   |
| 点赞 | POST   | `/api/articles/{id}/like`             | 是   | `{likeCount, liked}`                   |
| 点赞 | DELETE | `/api/articles/{id}/like`             | 是   | `{likeCount, liked}`                   |
| 通知 | GET    | `/api/notifications`                  | 是   | `{unread, list}`                       |
| 通知 | PUT    | `/api/notifications/read-all`         | 是   | `{}`                                   |
