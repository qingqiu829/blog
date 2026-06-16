// ============ 内置 Mock 数据库（内存态）============
// 模拟后端的几张表：user / article / comment / article_like / notification
// 数据存于内存，刷新页面后重置为初始种子数据。

function daysAgo(n) {
  const d = new Date()
  d.setDate(d.getDate() - n)
  return d.toISOString()
}

export const db = {
  // 当前已登录的 token -> userId 映射（模拟 Redis login:token:{token}）
  tokens: {},

  users: [
    { id: 1, username: 'admin', password: '123456', email: 'admin@blog.com', role: 1, createdTime: daysAgo(60) },
    { id: 2, username: 'alice', password: '123456', email: 'alice@blog.com', role: 0, createdTime: daysAgo(30) },
    { id: 3, username: 'bob', password: '123456', email: 'bob@blog.com', role: 0, createdTime: daysAgo(20) }
  ],

  articles: [
    {
      id: 101, title: '从零搭建一个 Spring Boot 博客系统',
      content: '这是我入职前的练手项目，目标是把 MVC、依赖注入、事务、AOP、拦截器这些核心概念串起来。\n\n后端用 Spring Boot 3 + MyBatis-Plus，缓存和分布式锁交给 Redis，异步通知用 RocketMQ 解耦。前端则用 Vue3 + Vite 实现一套清新简约的界面。\n\n本文记录搭建过程中的思路与踩坑。',
      authorId: 2, category: '后端', status: 1,
      viewCount: 1287, likeCount: 42, commentCount: 3, createdTime: daysAgo(2)
    },
    {
      id: 102, title: 'Redis 分布式锁的几种实现与坑',
      content: '分布式锁最朴素的实现是 SETNX + 过期时间。\n\n但要注意：锁误删问题（用唯一 value 校验）、锁续期问题（看门狗机制）、以及主从切换下的锁失效问题（RedLock）。本项目的点赞场景较简单，用 setIfAbsent 加 TTL 即可。',
      authorId: 3, category: '中间件', status: 1,
      viewCount: 964, likeCount: 31, commentCount: 1, createdTime: daysAgo(4)
    },
    {
      id: 103, title: 'RocketMQ 生产者与消费者入门',
      content: '消息队列的核心价值是解耦、削峰、异步。\n\n生产者发送消息到 Topic，消费者按消费组订阅。本项目用它把"发评论"和"通知作者"解耦：评论写入成功后发一条消息，消费者异步写站内通知，即使通知失败也不影响评论。',
      authorId: 2, category: '中间件', status: 1,
      viewCount: 745, likeCount: 18, commentCount: 0, createdTime: daysAgo(5)
    },
    {
      id: 104, title: 'MySQL 索引：什么时候建，建在哪',
      content: '索引能加速查询，但会拖慢写入并占用空间。\n\n经验法则：高频查询条件、排序字段、外键列适合建索引；区分度低的列（如性别、状态）单独建意义不大，但可做联合索引的一部分。本项目给 article 表建了 (status, created_time) 联合索引来加速首页列表。',
      authorId: 1, category: '数据库', status: 1,
      viewCount: 1532, likeCount: 56, commentCount: 0, createdTime: daysAgo(7)
    },
    {
      id: 105, title: '一篇还没写完的草稿',
      content: '这里随便记点东西，还没想好怎么展开……',
      authorId: 2, category: '随笔', status: 0,
      viewCount: 0, likeCount: 0, commentCount: 0, createdTime: daysAgo(1)
    }
  ],

  comments: [
    { id: 1001, articleId: 101, userId: 3, content: '写得很清晰，期待后续的实现细节！', createdTime: daysAgo(1) },
    { id: 1002, articleId: 101, userId: 1, content: '建议补充一下 AOP 切面的执行顺序。', createdTime: daysAgo(1) },
    { id: 1003, articleId: 101, userId: 2, content: '收到，下一篇会展开讲。', createdTime: daysAgo(0) },
    { id: 1004, articleId: 102, userId: 2, content: 'RedLock 那段很受用，谢谢分享。', createdTime: daysAgo(3) }
  ],

  // 点赞记录：{ articleId, userId }
  likes: [
    { articleId: 101, userId: 3 },
    { articleId: 104, userId: 2 }
  ],

  notifications: [
    { id: 9001, userId: 2, content: 'bob 评论了你的文章《从零搭建一个 Spring Boot 博客系统》', isRead: 0, createdTime: daysAgo(1) },
    { id: 9002, userId: 2, content: 'admin 评论了你的文章《从零搭建一个 Spring Boot 博客系统》', isRead: 0, createdTime: daysAgo(1) },
    { id: 9003, userId: 2, content: 'alice 评论了你的文章《RocketMQ 生产者与消费者入门》', isRead: 1, createdTime: daysAgo(3) }
  ],

  // 自增 ID 计数器
  seq: { user: 100, article: 200, comment: 2000, notification: 10000 }
}

export const CATEGORIES = ['后端', '前端', '数据库', '中间件', '随笔']

export function nextId(type) {
  return ++db.seq[type]
}

export function findUser(id) {
  return db.users.find((u) => u.id === id)
}

export function username(id) {
  return findUser(id)?.username || '已注销用户'
}
