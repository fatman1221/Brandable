import { defineStore } from 'pinia'
import http from '../api/http'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null'),
  }),
  getters: {
    role: (state) => state.user?.role || '',
    isAuthed: (state) => !!state.token,
  },
  actions: {
    async login(payload) {
      const res = await http.post('/auth/login', payload)
      this.token = res.data.token
      this.user = res.data.userInfo
      localStorage.setItem('token', this.token)
      localStorage.setItem('user', JSON.stringify(this.user))
      return res.data
    },
    async fetchProfile() {
      if (!this.token) return
      const res = await http.get('/auth/profile')
      this.user = res.data
      localStorage.setItem('user', JSON.stringify(this.user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    },
  },
})
