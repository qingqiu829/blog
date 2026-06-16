// ============ 全局 API 开关 ============
// 后端接口尚未实现时，USE_MOCK = true 使用内置假数据，所有页面均可独立演示。
// 后端接口实现后，将 USE_MOCK 改为 false，请求会走真实 /api 接口
// （vite.config.js 已配置 /api 代理到 http://localhost:8080）。
export const USE_MOCK = false 

// 真实接口基础路径
export const BASE_URL = '/api'

// 模拟网络延迟（毫秒），让 mock 更贴近真实体验
export const MOCK_DELAY = 300

// 统一返回码（与 PRD 第七节保持一致）
export const CODE = {
  SUCCESS: 200,
  BAD_REQUEST: 400,
  UNAUTHORIZED: 401,
  FORBIDDEN: 403,
  SERVER_ERROR: 500
}

// 登录 token 在 localStorage 中的 key
export const TOKEN_KEY = 'blog_token'
export const USER_KEY = 'blog_user'
