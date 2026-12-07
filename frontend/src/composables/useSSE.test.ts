import { mount, type VueWrapper } from '@vue/test-utils'
import { defineComponent } from 'vue'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { useSSE } from '@/composables/useSSE'

const { post } = vi.hoisted(() => ({
  post: vi.fn<() => Promise<{ data: { ticket: string } }>>()
}))

vi.mock('@/api', () => ({ default: { post } }))

const sources: EventSourceStub[] = []

class EventSourceStub {
  readonly close = vi.fn()
  readonly listeners = new Map<string, (event: { data: string }) => void>()
  onerror: ((event: Event) => void) | null = null

  constructor(readonly url: string) {
    sources.push(this)
  }

  addEventListener(type: string, listener: (event: { data: string }) => void) {
    this.listeners.set(type, listener)
  }
}

function pendingTicket() {
  let resolve!: (value: { data: { ticket: string } }) => void
  const promise = new Promise<{ data: { ticket: string } }>(resolvePromise => {
    resolve = resolvePromise
  })
  return { promise, resolve }
}

describe('通知订阅的连接生命周期契约', () => {
  let wrapper: VueWrapper | undefined
  let subscription: ReturnType<typeof useSSE>

  beforeEach(() => {
    vi.useFakeTimers()
    vi.stubGlobal('EventSource', EventSourceStub)
    sources.length = 0
    post.mockReset()
    post.mockResolvedValue({ data: { ticket: 'one-use-ticket' } })
    sessionStorage.setItem('token', 'test-token')
    wrapper = mount(defineComponent({
      setup() {
        subscription = useSSE()
        return () => null
      }
    }))
  })

  afterEach(() => {
    wrapper?.unmount()
    wrapper = undefined
    vi.clearAllTimers()
    vi.useRealTimers()
    vi.unstubAllGlobals()
    sessionStorage.clear()
  })

  it('没有登录 token 时不申请票据或建立连接', async () => {
    sessionStorage.removeItem('token')
    await subscription.connect()
    expect(post).not.toHaveBeenCalled()
    expect(sources).toHaveLength(0)
  })

  it('重复 connect 只保留一次票据请求和一条连接', async () => {
    const ticket = pendingTicket()
    post.mockReturnValueOnce(ticket.promise)
    const first = subscription.connect()
    await subscription.connect()
    expect(post).toHaveBeenCalledTimes(1)
    ticket.resolve({ data: { ticket: 'ticket/value' } })
    await first
    await subscription.connect()
    expect(post).toHaveBeenCalledTimes(1)
    expect(sources).toHaveLength(1)
    expect(sources[0].url).toContain('ticket=ticket%2Fvalue')
    expect(sources[0].url).not.toContain('test-token')
  })

  it('disconnect 后晚返回的票据不能建立连接', async () => {
    const ticket = pendingTicket()
    post.mockReturnValueOnce(ticket.promise)
    const connecting = subscription.connect()
    subscription.disconnect()
    ticket.resolve({ data: { ticket: 'obsolete-ticket' } })
    await connecting
    expect(sources).toHaveLength(0)
  })

  it('旧请求完成不能覆盖新一轮连接的所有权', async () => {
    const oldTicket = pendingTicket()
    const newTicket = pendingTicket()
    post.mockReturnValueOnce(oldTicket.promise).mockReturnValueOnce(newTicket.promise)
    const oldConnection = subscription.connect()
    subscription.disconnect()
    const newConnection = subscription.connect()
    oldTicket.resolve({ data: { ticket: 'obsolete-ticket' } })
    await oldConnection
    await subscription.connect()
    expect(post).toHaveBeenCalledTimes(2)
    newTicket.resolve({ data: { ticket: 'current-ticket' } })
    await newConnection
    expect(sources).toHaveLength(1)
    expect(sources[0].url).toContain('ticket=current-ticket')
  })

  it('连接出错只安排一次五秒重试，旧回调不影响新连接', async () => {
    await subscription.connect()
    const firstSource = sources[0]
    firstSource.onerror?.(new Event('error'))
    firstSource.onerror?.(new Event('error'))
    expect(firstSource.close).toHaveBeenCalledTimes(1)
    await vi.advanceTimersByTimeAsync(5000)
    expect(post).toHaveBeenCalledTimes(2)
    expect(sources).toHaveLength(2)
    firstSource.onerror?.(new Event('error'))
    expect(sources[1].close).not.toHaveBeenCalled()
    firstSource.listeners.get('notification')?.({
      data: JSON.stringify({ id: 1, isRead: false })
    })
    expect(subscription.notifications.value).toHaveLength(0)
    sources[1].listeners.get('notification')?.({
      data: JSON.stringify({ id: 2, isRead: false })
    })
    expect(subscription.notifications.value).toEqual([{ id: 2, isRead: false }])
    expect(subscription.unreadCount.value).toBe(1)
  })

  it.each(['票据失败', '连接失败'])('disconnect 取消%s产生的重连', async failure => {
    if (failure === '票据失败') post.mockRejectedValueOnce(new Error('offline'))
    await subscription.connect()
    if (failure === '连接失败') sources[0].onerror?.(new Event('error'))
    subscription.disconnect()
    await vi.advanceTimersByTimeAsync(10000)
    expect(post).toHaveBeenCalledTimes(1)
  })

  it('组件卸载后取消重连且不接受新的 connect', async () => {
    await subscription.connect()
    sources[0].onerror?.(new Event('error'))
    wrapper?.unmount()
    wrapper = undefined
    await vi.advanceTimersByTimeAsync(10000)
    await subscription.connect()
    expect(post).toHaveBeenCalledTimes(1)
  })

  it('组件卸载后晚返回的票据不再建立连接', async () => {
    const ticket = pendingTicket()
    post.mockReturnValueOnce(ticket.promise)
    const connecting = subscription.connect()
    wrapper?.unmount()
    wrapper = undefined
    ticket.resolve({ data: { ticket: 'obsolete-ticket' } })
    await connecting
    expect(sources).toHaveLength(0)
  })

  it.each(['主动断开', '组件卸载'])('%s关闭健康连接并隔离旧回调', async action => {
    await subscription.connect()
    const source = sources[0]
    if (action === '主动断开') {
      subscription.disconnect()
    } else {
      wrapper?.unmount()
      wrapper = undefined
    }
    expect(source.close).toHaveBeenCalledTimes(1)
    source.listeners.get('notification')?.({
      data: JSON.stringify({ id: 1, isRead: false })
    })
    source.onerror?.(new Event('error'))
    await vi.advanceTimersByTimeAsync(10000)
    expect(subscription.notifications.value).toHaveLength(0)
    expect(subscription.unreadCount.value).toBe(0)
    expect(post).toHaveBeenCalledTimes(1)
  })
})
