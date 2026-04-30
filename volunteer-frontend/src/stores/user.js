import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/api/index'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const avatarTs = ref(Date.now())

  const isLoggedIn = computed(() => !!token.value)
  const userType = computed(() => userInfo.value?.userType || 0)
  const isVolunteer = computed(() => userType.value === 1)
  const isOrganizer = computed(() => userType.value === 2)
  const isAdmin = computed(() => userType.value === 3)
  const userId = computed(() => userInfo.value?.id || null)

  function setLogin(data) {
    token.value = data.token
    userInfo.value = data
    localStorage.setItem('token', data.token)
    localStorage.setItem('userInfo', JSON.stringify(data))
  }

  function updateUserInfo(data) {
    userInfo.value = { ...userInfo.value, ...data }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    if (data.avatar !== undefined) {
      avatarTs.value = Date.now()
    }
  }

  async function logout() {
    // Call backend to clear Redis token
    if (token.value) {
      try {
        await request.post('/user/logout')
      } catch {
        // silently ignore if logout API fails
      }
    }
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token,
    userInfo,
    avatarTs,
    isLoggedIn,
    userType,
    isVolunteer,
    isOrganizer,
    isAdmin,
    userId,
    setLogin,
    updateUserInfo,
    logout
  }
})
