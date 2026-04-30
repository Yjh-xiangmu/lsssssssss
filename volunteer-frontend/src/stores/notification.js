import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUnreadCount } from '@/api/notification'

export const useNotificationStore = defineStore('notification', () => {
  const unreadCount = ref(0)

  async function fetchUnreadCount() {
    try {
      const res = await getUnreadCount()
      unreadCount.value = res.data?.unreadCount || 0
    } catch {
      // silently ignore
    }
  }

  function decrementUnread() {
    if (unreadCount.value > 0) unreadCount.value--
  }

  function resetUnread() {
    unreadCount.value = 0
  }

  return {
    unreadCount,
    fetchUnreadCount,
    decrementUnread,
    resetUnread
  }
})
