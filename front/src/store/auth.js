import { defineStore } from 'pinia'
import { api } from '@/api'
import { TOKEN_KEY, USER_KEY } from '@/api/config'

// ============ 登录态管理 ============
export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  }),
  getters: {
    isLoggedIn: (s) => !!s.token,
    isAdmin: (s) => s.user?.role === 1
  },
  actions: {
    async login(form) {
      const data = await api.login(form)
      this.token = data.token
      this.user = data.user
      localStorage.setItem(TOKEN_KEY, data.token)
      localStorage.setItem(USER_KEY, JSON.stringify(data.user))
      return data
    },
    async register(form) {
      return api.register(form)
    },
    async logout() {
      try {
        await api.logout()
      } finally {
        this.token = ''
        this.user = null
        localStorage.removeItem(TOKEN_KEY)
        localStorage.removeItem(USER_KEY)
      }
    }
  }
})
