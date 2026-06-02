class WebSocketClient {
  constructor() {
    this.ws = null
    this.url = ''
    this.userId = ''
    this.reconnectTimer = null
    this.heartbeatTimer = null
    this.listeners = new Map() // type -> Set<callback>
    this.isConnected = false
  }

  connect(userId) {
    this.userId = userId
    const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
    const host = window.location.host
    this.url = `${protocol}://${host}/ws`
    this._doConnect()
  }

  _doConnect() {
    if (this.ws) {
      this.ws.close()
    }
    this.ws = new WebSocket(this.url)

    this.ws.onopen = () => {
      console.log('[WS] Connected')
      this.isConnected = true
      // 发送认证消息
      this.send({ type: 'auth', userId: this.userId })
      // 启动心跳
      this._startHeartbeat()
    }

    this.ws.onmessage = (event) => {
      try {
        const msg = JSON.parse(event.data)
        console.log('[WS] Received:', msg)
        // 分发消息给监听者
        const callbacks = this.listeners.get(msg.type)
        if (callbacks) {
          callbacks.forEach(cb => cb(msg))
        }
        // 通用监听
        const allCallbacks = this.listeners.get('*')
        if (allCallbacks) {
          allCallbacks.forEach(cb => cb(msg))
        }
      } catch (e) {
        console.error('[WS] Parse error:', e)
      }
    }

    this.ws.onclose = () => {
      console.log('[WS] Disconnected')
      this.isConnected = false
      this._stopHeartbeat()
      // 自动重连（3秒后）
      if (this.userId) {
        this.reconnectTimer = setTimeout(() => this._doConnect(), 3000)
      }
    }

    this.ws.onerror = (error) => {
      console.error('[WS] Error:', error)
    }
  }

  send(data) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(data))
    }
  }

  // 监听指定类型消息
  on(type, callback) {
    if (!this.listeners.has(type)) {
      this.listeners.set(type, new Set())
    }
    this.listeners.get(type).add(callback)
  }

  // 取消监听
  off(type, callback) {
    const callbacks = this.listeners.get(type)
    if (callbacks) {
      callbacks.delete(callback)
    }
  }

  _startHeartbeat() {
    this._stopHeartbeat()
    this.heartbeatTimer = setInterval(() => {
      this.send({ type: 'heartbeat' })
    }, 30000)
  }

  _stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  disconnect() {
    this.userId = ''
    this._stopHeartbeat()
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
    this.isConnected = false
  }
}

// 单例
const wsClient = new WebSocketClient()
export default wsClient
