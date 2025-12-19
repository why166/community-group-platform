import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('mall_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('mall_userInfo') || 'null'))
  
  const isLoggedIn = computed(() => !!token.value)
  const userId = computed(() => userInfo.value?.id || null)
  const nickname = computed(() => userInfo.value?.nickname || '游客')
  const avatar = computed(() => userInfo.value?.avatar || '')
  const phone = computed(() => userInfo.value?.phone || '')
  
  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('mall_token', newToken)
  }
  
  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('mall_userInfo', JSON.stringify(info))
  }
  
  function login(tokenValue, info) {
    setToken(tokenValue)
    setUserInfo(info)
  }
  
  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('mall_token')
    localStorage.removeItem('mall_userInfo')
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    userId,
    nickname,
    avatar,
    phone,
    setToken,
    setUserInfo,
    login,
    logout
  }
})
