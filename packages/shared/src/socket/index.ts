import { ref, shallowRef } from 'vue'
import type { WSMessage, WSMessageType, Message } from '../types'

// 仅在开发环境输出详细日志
const isDev = import.meta.env?.DEV ?? false

export interface SocketOptions {
  url: string
  token: string
  reconnectInterval?: number
  maxReconnectAttempts?: number
  heartbeatInterval?: number
}

export type MessageHandler = (message: WSMessage) => void

class WebSocketClient {
  private ws: WebSocket | null = null
  private options: SocketOptions
  private reconnectAttempts = 0
  private reconnectTimer: number | null = null
  private heartbeatTimer: number | null = null
  private messageSeq = 0
  private handlers: Map<string, Set<MessageHandler>> = new Map()
  private pendingMessages: WSMessage[] = []
  private kickedByOtherDevice = false  // 是否被其他设备踢下线

  public connected = ref(false)
  public connecting = ref(false)
  public kicked = ref(false)  // 暴露给外部检测是否被踢

  constructor(options: SocketOptions) {
    this.options = {
      reconnectInterval: 3000,
      maxReconnectAttempts: 10,
      heartbeatInterval: 30000,
      ...options
    }
  }

  public connect(): void {
    if (this.ws?.readyState === WebSocket.OPEN || this.connecting.value) {
      return
    }

    this.connecting.value = true

    const url = `${this.options.url}?token=${this.options.token}`
    this.ws = new WebSocket(url)

    this.ws.onopen = () => {
      console.log('[WebSocket] Connected')
      this.connected.value = true
      this.connecting.value = false
      this.reconnectAttempts = 0
      this.startHeartbeat()
      this.flushPendingMessages()
    }

    this.ws.onclose = (event) => {
      console.log('[WebSocket] Closed', event.code, event.reason)
      this.connected.value = false
      this.connecting.value = false
      this.stopHeartbeat()
      this.tryReconnect()
    }

    this.ws.onerror = (error) => {
      console.error('[WebSocket] Error', error)
      this.connecting.value = false
    }

    this.ws.onmessage = (event) => {
      try {
        const message: WSMessage = JSON.parse(event.data)
        this.handleMessage(message)
      } catch (error) {
        console.error('[WebSocket] Parse message error', error)
      }
    }
  }

  public disconnect(): void {
    this.stopHeartbeat()
    this.clearReconnectTimer()
    this.reconnectAttempts = this.options.maxReconnectAttempts!

    if (this.ws) {
      this.ws.close(1000, 'Client disconnect')
      this.ws = null
    }

    this.connected.value = false
  }

  public send(type: WSMessageType | string, data: any): void {
    const message: WSMessage = {
      type: type as WSMessageType,
      data,
      timestamp: Date.now(),
      seq: ++this.messageSeq
    }

    if (this.ws?.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(message))
    } else {
      this.pendingMessages.push(message)
    }
  }

  public on(type: string, handler: MessageHandler): () => void {
    if (!this.handlers.has(type)) {
      this.handlers.set(type, new Set())
    }
    this.handlers.get(type)!.add(handler)

    return () => {
      this.handlers.get(type)?.delete(handler)
    }
  }

  public off(type: string, handler?: MessageHandler): void {
    if (handler) {
      this.handlers.get(type)?.delete(handler)
    } else {
      this.handlers.delete(type)
    }
  }

  private handleMessage(message: WSMessage): void {
    // 处理心跳响应
    if (message.type === 'PONG') {
      return
    }

    // 处理被踢下线消息
    if (message.type === 'KICKED') {
      console.warn('[WebSocket] Kicked by other device:', message.data)
      this.kickedByOtherDevice = true
      this.kicked.value = true
      // 不要重连，直接断开
      this.reconnectAttempts = this.options.maxReconnectAttempts!
    }

    // 触发对应类型的处理器
    const handlers = this.handlers.get(message.type)
    if (handlers) {
      handlers.forEach(handler => handler(message))
    }

    // 触发通用处理器
    const allHandlers = this.handlers.get('*')
    if (allHandlers) {
      allHandlers.forEach(handler => handler(message))
    }
  }

  private startHeartbeat(): void {
    this.stopHeartbeat()
    this.heartbeatTimer = window.setInterval(() => {
      if (this.ws?.readyState === WebSocket.OPEN) {
        this.send('PING', {})
      }
    }, this.options.heartbeatInterval)
  }

  private stopHeartbeat(): void {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  private tryReconnect(): void {
    if (this.reconnectAttempts >= this.options.maxReconnectAttempts!) {
      console.warn('[WebSocket] Max reconnect attempts reached')
      return
    }

    this.clearReconnectTimer()
    this.reconnectTimer = window.setTimeout(() => {
      this.reconnectAttempts++
      if (isDev) {
        console.log(`[WebSocket] Reconnecting... (${this.reconnectAttempts}/${this.options.maxReconnectAttempts})`)
      }
      this.connect()
    }, this.options.reconnectInterval)
  }

  private clearReconnectTimer(): void {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
  }

  private flushPendingMessages(): void {
    while (this.pendingMessages.length > 0) {
      const message = this.pendingMessages.shift()!
      if (this.ws?.readyState === WebSocket.OPEN) {
        this.ws.send(JSON.stringify(message))
      }
    }
  }
}

// 全局 WebSocket 实例
let wsClient: WebSocketClient | null = null

export const initWebSocket = (options: SocketOptions): WebSocketClient => {
  if (wsClient) {
    wsClient.disconnect()
  }
  wsClient = new WebSocketClient(options)
  return wsClient
}

export const getWebSocket = (): WebSocketClient | null => {
  return wsClient
}

export const useWebSocket = () => {
  const client = shallowRef(wsClient)

  const connect = (options: SocketOptions) => {
    client.value = initWebSocket(options)
    client.value.connect()
    return client.value
  }

  const disconnect = () => {
    client.value?.disconnect()
  }

  return {
    client,
    connect,
    disconnect,
    connected: wsClient?.connected || ref(false),
    connecting: wsClient?.connecting || ref(false)
  }
}
