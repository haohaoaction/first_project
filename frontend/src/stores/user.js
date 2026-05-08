import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref({})
  const token = ref('')

  // Initialize from sessionStorage
  const init = () => {
    const storedUser = sessionStorage.getItem('user')
    const storedToken = sessionStorage.getItem('userToken')
    if (storedUser) {
      try {
        userInfo.value = JSON.parse(storedUser)
      } catch (e) {
        console.error('Failed to parse user info', e)
      }
    }
    if (storedToken) {
      token.value = storedToken
    }
  }

  const setUserInfo = (info) => {
    userInfo.value = info
    sessionStorage.setItem('user', JSON.stringify(info))
  }

  const setToken = (newToken) => {
    token.value = newToken
    sessionStorage.setItem('userToken', newToken)
  }

  const logout = () => {
    userInfo.value = {}
    token.value = ''
    sessionStorage.removeItem('user')
    sessionStorage.removeItem('userToken')
  }

  // Initialize on store creation
  init()

  return {
    userInfo,
    token,
    setUserInfo,
    setToken,
    logout
  }
})
