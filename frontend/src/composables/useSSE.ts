/**
 * SSE 通知连接管理 composable
 */
import { ref, onUnmounted } from 'vue'
import request from '@/api'

export interface NotificationItem {
  id: number | string
  isRead: boolean
  title?: string
  content?: string
  createTime?: string
  [key: string]: unknown
}

export function useSSE() {
  const notifications = ref<NotificationItem[]>([])
  const unreadCount = ref(0)
  let eventSource: EventSource | null = null

  async function connect() {
    const token = sessionStorage.getItem('token')
    if (!token) return

    // 先在正常鉴权下换取短期一次性票据，避免登录 token 暴露到 SSE 的 URL
    let ticket: string
    try {
      const res = await request.post('/notification/subscribe-ticket')
      ticket = (res.data as { ticket?: string })?.ticket || ''
      if (!ticket) return
    } catch {
      // 票据签发失败，稍后重试
      setTimeout(connect, 5000)
      return
    }

    const baseUrl = import.meta.env.VITE_API_BASE_URL || '/api'
    const url = `${baseUrl}/notification/subscribe?ticket=${encodeURIComponent(ticket)}`

    eventSource = new EventSource(url)

    eventSource.addEventListener('connected', () => {
      // SSE 连接成功
    })

    eventSource.addEventListener('notification', (event) => {
      try {
        const data = JSON.parse(event.data) as NotificationItem
        notifications.value.unshift(data)
        if (!data.isRead) {
          unreadCount.value++
        }
      } catch {
        // 解析失败忽略
      }
    })

    eventSource.onerror = () => {
      eventSource?.close()
      // 5 秒后重连
      setTimeout(connect, 5000)
    }
  }

  function disconnect() {
    eventSource?.close()
    eventSource = null
  }

  async function fetchList() {
    try {
      const res = await request.get('/notification/list')
      notifications.value = (res.data || []) as NotificationItem[]
    } catch {
      // ignore
    }
  }

  async function fetchUnreadCount() {
    try {
      const res = await request.get('/notification/unread-count')
      unreadCount.value = res.data?.count || 0
    } catch {
      // ignore
    }
  }

  async function markAsRead(id: number | string) {
    try {
      await request.put(`/notification/read/${id}`)
      const item = notifications.value.find(n => n.id === id)
      if (item) {
        item.isRead = true
        unreadCount.value = Math.max(0, unreadCount.value - 1)
      }
    } catch {
      // ignore
    }
  }

  async function markAllAsRead() {
    try {
      await request.put('/notification/read-all')
      notifications.value.forEach(n => { n.isRead = true })
      unreadCount.value = 0
    } catch {
      // ignore
    }
  }

  onUnmounted(() => {
    disconnect()
  })

  return {
    notifications,
    unreadCount,
    connect,
    disconnect,
    fetchList,
    fetchUnreadCount,
    markAsRead,
    markAllAsRead
  }
}
