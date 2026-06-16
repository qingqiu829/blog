// ============ Mock 接口实现 ============
// 模拟后端 16 个接口的行为，返回与真实接口一致的数据结构。
// 抛出的错误用 { code, message } 形态，与 request.js 的 ApiError 对齐。
import { db, nextId, findUser, username, CATEGORIES } from './db'
import { MOCK_DELAY, CODE, TOKEN_KEY } from '../config'

class MockError extends Error {
  constructor(code, message) {
    super(message)
    this.code = code
  }
}

// 模拟网络延迟
function delay(data) {
  return new Promise((resolve) => setTimeout(() => resolve(data), MOCK_DELAY))
}

// 从当前 localStorage 的 token 解析出登录用户（模拟拦截器 + ThreadLocal）
function currentUser() {
  const token = localStorage.getItem(TOKEN_KEY)
  const userId = token ? db.tokens[token] : null
  if (!userId) return null
  return findUser(userId)
}

function requireLogin() {
  const user = currentUser()
  if (!user) throw new MockError(CODE.UNAUTHORIZED, '请先登录')
  return user
}

function genToken() {
  return 'mock-' + Math.random().toString(36).slice(2) + Date.now().toString(36)
}

// 组装对外的文章视图（带作者名、是否已点赞）
function viewArticle(a, viewer) {
  return {
    id: a.id,
    title: a.title,
    content: a.content,
    authorId: a.authorId,
    authorName: username(a.authorId),
    category: a.category,
    status: a.status,
    viewCount: a.viewCount,
    likeCount: a.likeCount,
    commentCount: a.commentCount,
    createdTime: a.createdTime,
    liked: viewer ? db.likes.some((l) => l.articleId === a.id && l.userId === viewer.id) : false
  }
}

function listItem(a) {
  return {
    id: a.id,
    title: a.title,
    content: a.content,
    authorId: a.authorId,
    authorName: username(a.authorId),
    category: a.category,
    viewCount: a.viewCount,
    likeCount: a.likeCount,
    commentCount: a.commentCount,
    createdTime: a.createdTime
  }
}

// ====================== 用户模块 ======================
export const mockApi = {
  // POST /api/user/register
  register({ username: uname, password, email }) {
    if (!uname || !password || !email) throw new MockError(CODE.BAD_REQUEST, '请填写完整信息')
    if (db.users.some((u) => u.username === uname)) {
      throw new MockError(CODE.BAD_REQUEST, '用户名已存在')
    }
    const user = {
      id: nextId('user'), username: uname, password, email, role: 0,
      createdTime: new Date().toISOString()
    }
    db.users.push(user)
    return delay({ id: user.id, username: user.username })
  },

  // POST /api/user/login
  login({ username: uname, password }) {
    const user = db.users.find((u) => u.username === uname)
    if (!user || user.password !== password) {
      throw new MockError(CODE.BAD_REQUEST, '用户名或密码错误')
    }
    const token = genToken()
    db.tokens[token] = user.id
    return delay({
      token,
      user: { id: user.id, username: user.username, email: user.email, role: user.role }
    })
  },

  // POST /api/user/logout
  logout() {
    const token = localStorage.getItem(TOKEN_KEY)
    if (token) delete db.tokens[token]
    return delay({})
  },

  // ====================== 文章模块 ======================
  // GET /api/articles?category=
  listArticles({ category } = {}) {
    const viewer = currentUser()
    let list = db.articles.filter((a) => a.status === 1)
    if (category) list = list.filter((a) => a.category === category)
    list = [...list].sort((a, b) => new Date(b.createdTime) - new Date(a.createdTime))
    return delay({ total: list.length, list: list.map(listItem), categories: CATEGORIES })
  },

  // GET /api/articles/hot
  hotArticles() {
    const list = [...db.articles]
      .filter((a) => a.status === 1)
      .sort((a, b) => b.viewCount - a.viewCount)
      .slice(0, 10)
      .map((a, i) => ({ rank: i + 1, ...listItem(a) }))
    return delay(list)
  },

  // GET /api/articles/{id}
  getArticle(id) {
    const a = db.articles.find((x) => x.id === Number(id))
    if (!a) throw new MockError(CODE.BAD_REQUEST, '文章不存在或已删除')
    const viewer = currentUser()
    // 草稿仅作者本人可见
    if (a.status === 0 && (!viewer || viewer.id !== a.authorId)) {
      throw new MockError(CODE.FORBIDDEN, '该文章尚未发布')
    }
    a.viewCount += 1 // 模拟阅读数 +1
    return delay(viewArticle(a, viewer))
  },

  // POST /api/articles/publish
  createArticle({ title, content, category, status }) {
    const user = requireLogin()
    if (!title || !content) throw new MockError(CODE.BAD_REQUEST, '标题和正文不能为空')
    const a = {
      id: nextId('article'), title, content,
      authorId: user.id, category: category || '随笔',
      status: status ?? 1, viewCount: 0, likeCount: 0, commentCount: 0,
      createdTime: new Date().toISOString()
    }
    db.articles.push(a)
    return delay({ id: a.id })
  },

  // PUT /api/articles/{id}/update
  updateArticle(id, { title, content, category, status }) {
    const user = requireLogin()
    const a = db.articles.find((x) => x.id === Number(id))
    if (!a) throw new MockError(CODE.BAD_REQUEST, '文章不存在')
    if (a.authorId !== user.id) throw new MockError(CODE.FORBIDDEN, '只能编辑自己的文章')
    Object.assign(a, {
      title: title ?? a.title,
      content: content ?? a.content,
      category: category ?? a.category,
      status: status ?? a.status
    })
    return delay({ id: a.id })
  },

  // DELETE /api/articles/{id}/delete
  deleteArticle(id) {
    const user = requireLogin()
    const idx = db.articles.findIndex((x) => x.id === Number(id))
    if (idx === -1) throw new MockError(CODE.BAD_REQUEST, '文章不存在')
    const a = db.articles[idx]
    if (a.authorId !== user.id && user.role !== 1) {
      throw new MockError(CODE.FORBIDDEN, '无权删除该文章')
    }
    db.articles.splice(idx, 1)
    db.comments = db.comments.filter((c) => c.articleId !== a.id)
    db.likes = db.likes.filter((l) => l.articleId !== a.id)
    return delay({})
  },

  // ====================== 评论模块 ======================
  // GET /api/articles/{id}/comments
  listComments(articleId) {
    const list = db.comments
      .filter((c) => c.articleId === Number(articleId))
      .sort((a, b) => new Date(a.createdTime) - new Date(b.createdTime))
      .map((c) => ({
        id: c.id, articleId: c.articleId, userId: c.userId,
        userName: username(c.userId), content: c.content, createdTime: c.createdTime
      }))
    return delay(list)
  },

  // POST /api/articles/{id}/comments/publish
  addComment(articleId, { content }) {
    const user = requireLogin()
    const a = db.articles.find((x) => x.id === Number(articleId))
    if (!a || a.status !== 1) throw new MockError(CODE.BAD_REQUEST, '文章不存在或未发布')
    if (!content?.trim()) throw new MockError(CODE.BAD_REQUEST, '评论内容不能为空')
    const c = {
      id: nextId('comment'), articleId: a.id, userId: user.id,
      content: content.trim(), createdTime: new Date().toISOString()
    }
    db.comments.push(c)
    a.commentCount += 1
    // 模拟 RocketMQ 异步通知作者（自己评论自己不通知）
    if (a.authorId !== user.id) {
      db.notifications.unshift({
        id: nextId('notification'), userId: a.authorId,
        content: `${user.username} 评论了你的文章《${a.title}》`,
        isRead: 0, createdTime: new Date().toISOString()
      })
    }
    return delay({
      id: c.id, userName: user.username, content: c.content, createdTime: c.createdTime
    })
  },

  // DELETE /api/articles/comments/{id}
  deleteComment(id) {
    const user = requireLogin()
    const idx = db.comments.findIndex((c) => c.id === Number(id))
    if (idx === -1) throw new MockError(CODE.BAD_REQUEST, '评论不存在')
    const c = db.comments[idx]
    if (c.userId !== user.id && user.role !== 1) {
      throw new MockError(CODE.FORBIDDEN, '无权删除该评论')
    }
    db.comments.splice(idx, 1)
    const a = db.articles.find((x) => x.id === c.articleId)
    if (a && a.commentCount > 0) a.commentCount -= 1
    return delay({})
  },

  // ====================== 点赞模块 ======================
  // POST /api/articles/{id}/like
  like(articleId) {
    const user = requireLogin()
    const a = db.articles.find((x) => x.id === Number(articleId))
    if (!a) throw new MockError(CODE.BAD_REQUEST, '文章不存在')
    const exists = db.likes.some((l) => l.articleId === a.id && l.userId === user.id)
    if (exists) throw new MockError(CODE.BAD_REQUEST, '已点赞')
    db.likes.push({ articleId: a.id, userId: user.id })
    a.likeCount += 1
    return delay({ likeCount: a.likeCount, liked: true })
  },

  // DELETE /api/articles/{id}/like
  unlike(articleId) {
    const user = requireLogin()
    const a = db.articles.find((x) => x.id === Number(articleId))
    if (!a) throw new MockError(CODE.BAD_REQUEST, '文章不存在')
    const idx = db.likes.findIndex((l) => l.articleId === a.id && l.userId === user.id)
    if (idx === -1) throw new MockError(CODE.BAD_REQUEST, '尚未点赞')
    db.likes.splice(idx, 1)
    if (a.likeCount > 0) a.likeCount -= 1
    return delay({ likeCount: a.likeCount, liked: false })
  },

  // ====================== 通知模块 ======================
  // GET /api/notifications
  listNotifications() {
    const user = requireLogin()
    const list = db.notifications
      .filter((n) => n.userId === user.id)
      .sort((a, b) => new Date(b.createdTime) - new Date(a.createdTime))
    const unread = list.filter((n) => n.isRead === 0).length
    return delay({ unread, list: list.map((n) => ({ ...n })) })
  },

  // PUT /api/notifications/read-all
  readAll() {
    const user = requireLogin()
    db.notifications.forEach((n) => {
      if (n.userId === user.id) n.isRead = 1
    })
    return delay({})
  }
}
