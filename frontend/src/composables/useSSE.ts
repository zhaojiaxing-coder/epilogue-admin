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
  let reconnectTimer: ReturnType<typeof setTimeout> | null = null
  let generation = 0
  let connecting = false
  let active = false
  let disposed = false

  function scheduleReconnect() {
    if (!active || reconnectTimer !== null) return
    reconnectTimer = setTimeout(() => {
      reconnectTimer = null
      void connect()
    }, 5000)
  }

  async function connect() {
    if (disposed || connecting || eventSource || reconnectTimer !== null) return
    const token = sessionStorage.getItem('token')
    if (!token) return

    active = true
    connecting = true
    const currentGeneration = generation
    try {
      const res = await request.post('/notification/subscribe-ticket')
      if (!active || currentGeneration !== generation) return
      const ticket = (res.data as { ticket?: string })?.ticket || ''
      if (!ticket) return

      const baseUrl = import.meta.env.VITE_API_BASE_URL || '/api'
      const url = `${baseUrl}/notification/subscribe?ticket=${encodeURIComponent(ticket)}`
      const source = new EventSource(url)
      eventSource = source

      source.addEventListener('notification', (event) => {
        if (source !== eventSource) return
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

      source.onerror = () => {
        if (source !== eventSource) return
        source.close()
        eventSource = null
        scheduleReconnect()
      }
    } catch {
      if (active && currentGeneration === generation) scheduleReconnect()
    } finally {
      if (currentGeneration === generation) connecting = false
    }
  }

  function disconnect() {
    active = false
    generation++
    connecting = false
    if (reconnectTimer !== null) {
      clearTimeout(reconnectTimer)
      reconnectTimer = null
    }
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
    disposed = true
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
