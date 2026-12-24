import { defineStore } from 'pinia'
import api from './api'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null')
  }),
  getters: {
    logged: s => !!s.token,
    isAdmin: s => s.user?.role === 'ADMIN',
    isSeller: s => ['SELLER', 'ADMIN'].includes(s.user?.role)
  },
  actions: {
    async login(form) {
      const data = await api.post('/auth/login', form)
      this.token = data.token; this.user = data.user
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data.user))
    },
    async refresh() {
      if (!this.token) return
      try { this.user = await api.get('/auth/me'); localStorage.setItem('user', JSON.stringify(this.user)) }
      catch { this.logout() }
    },
    logout() {
      this.token = ''; this.user = null
      localStorage.removeItem('token'); localStorage.removeItem('user')
    }
  }
})