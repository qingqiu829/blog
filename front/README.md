# 清简博客 · 前端

博客系统的前端实现，基于 **Vue3 + Vite**，界面清新简约。配合后端《博客系统PRD》《博客系统技术方案》使用。

后端接口尚在开发中，前端**内置了一套 Mock 数据**，无需后端即可独立运行、演示全部页面；后端就绪后改一个开关即可对接真实接口。

> 本前端工程位于 `blog/front`，与后端 `blog/backend` 同属 `blog/` 目录下。

## 快速开始

```bash
cd blog/front
npm install
npm run dev
```

浏览器会自动打开 http://localhost:5173 。

演示账号：`alice / 123456`（另有 `admin / 123456` 为管理员，可删除任意文章和评论）。

## Mock 模式 / 真实接口切换

打开 `src/api/config.js`：

```js
export const USE_MOCK = true   // true = 内置假数据；false = 走真实后端 /api
```

- `true`：所有请求由 `src/api/mock/` 内的内存数据库响应，刷新页面后数据重置。
- `false`：请求走 `axios` 发往 `/api`，`vite.config.js` 已配置代理到 `http://localhost:8080`（Spring Boot 默认端口，可按需修改）。

切换时**前端代码无需改动**——`src/api/index.js` 已按同一套方法签名分别对接 mock 与真实接口。

## 已实现页面（对应 PRD）

| 页面 | 路由 | 涉及接口 |
|------|------|----------|
| 文章列表 / 分类筛选 | `/` | `GET /api/articles` |
| 热门榜单 Top10 | `/hot` | `GET /api/articles/hot` |
| 文章详情 / 点赞 / 评论 | `/article/:id` | `GET /api/articles/{id}`、`{id}/comments`、`like` |
| 写 / 编辑文章 | `/editor/:id?` | `POST/PUT/DELETE /api/articles` |
| 通知中心 | `/notifications` | `GET /api/notifications`、`read-all` |
| 登录 / 注册 | `/login`、`/register` | `POST /api/user/login`、`register` |

16 个接口全部已在前端封装，见 `src/api/index.js`。

## 接口约定

统一返回体（与 PRD 第七节一致）：

```json
{ "code": 200, "message": "success", "data": {} }
```

- 登录后端返回 `data.token`，前端存入 `localStorage`，后续请求自动带 `Authorization` 请求头。
- `code=401` 时前端自动清除登录态并跳转登录页。
- 业务错误的 `message` 会以 Toast 形式提示用户。

> 注意：真实后端需保证返回字段命名与 mock 一致（如文章列表项含 `authorName`、`viewCount`、`likeCount`、`commentCount` 等驼峰字段）。详见 `src/api/mock/index.js` 中各接口的返回结构，可作为后端实现的字段参照。

## 目录结构

```
blog/
├── backend/                    # Spring Boot 后端工程
└── front/                      # 当前前端工程
    ├── index.html
    ├── vite.config.js          # 含 /api 代理配置
    ├── package.json
    └── src/
        ├── main.js
        ├── App.vue             # 布局外壳：导航栏 + 全局 Toast
        ├── router/             # 路由 + 登录守卫
        ├── store/auth.js       # 登录态（Pinia）
        ├── styles/main.css     # 设计变量与通用样式
        ├── components/         # 复用组件（文章卡片等）
        ├── views/              # 各页面
        ├── composables/        # useToast 等
        ├── utils/              # 时间格式化等
        └── api/
            ├── config.js       # ★ Mock 开关、基础配置
            ├── index.js        # ★ 统一 API 入口（mock / 真实切换）
            ├── request.js      # axios 封装（真实后端用）
            └── mock/           # 内置假数据与接口模拟
```

## 技术栈

Vue 3（`<script setup>`）、Vue Router 4、Pinia、Axios、Vite 5。
