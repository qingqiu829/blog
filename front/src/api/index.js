// ============ 统一 API 入口 ============
// 根据 USE_MOCK 决定走内置 mock 还是真实后端。
// 业务代码只需 import { api } from '@/api'，无需关心数据来源。
import { USE_MOCK } from './config'
import { mockApi } from './mock'
import http from './request'

// 真实后端实现：每个方法对应 PRD 接口清单的一条
// 路径划分原则：/api/articles 及其子路径的【读接口全部用 GET 且公开】，
// 【写接口一律用独立功能子路径（publish/update/delete/like 等）且需登录】，
// 读写不共用同一路径，拦截器可按路径白名单精确区分，无需判断请求方法。
const realApi = {
  register: (data) => http.post('/user/register', data),
  login: (data) => http.post('/user/login', data),
  logout: () => http.post('/user/logout'),

  // —— 文章：读（公开 GET）——
  listArticles: (params) => http.get('/articles', { params }),
  hotArticles: () => http.get('/articles/hot'),
  getArticle: (id) => http.get(`/articles/${id}`),
  // —— 文章：写（需登录）——
  createArticle: (data) => http.post('/articles/publish', data),
  updateArticle: (id, data) => http.put(`/articles/${id}/update`, data),
  deleteArticle: (id) => http.delete(`/articles/${id}/delete`),

  // —— 评论：读（公开 GET）——
  listComments: (articleId) => http.get(`/articles/${articleId}/comments`),
  // —— 评论：写（需登录）——
  addComment: (articleId, data) => http.post(`/articles/${articleId}/comments/publish`, data),
  deleteComment: (id) => http.delete(`/articles/comments/${id}`),

  // —— 点赞（需登录；点赞/取消同路径不同方法，均需登录，不涉及公开读）——
  like: (articleId) => http.post(`/articles/${articleId}/like`),
  unlike: (articleId) => http.delete(`/articles/${articleId}/like`),

  listNotifications: () => http.get('/notifications'),
  readAll: () => http.put('/notifications/read-all')
}

export const api = USE_MOCK ? mockApi : realApi
export { USE_MOCK }
