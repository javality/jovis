import { defineStore } from 'pinia'
import { ref } from 'vue'
import wsClient from '@/utils/websocket'
import { useChatStore } from '@/stores/chat'

export const useWebSocketStore = defineStore('websocket', () => {
  const connected = ref(false)
  const lastMessage = ref(null)

  function connect(userId) {
    wsClient.connect(userId)
    wsClient.on('*', (msg) => {
      lastMessage.value = msg
    })
    // 全局监听新消息，更新会话列表和未读计数
    wsClient.on('chat', (msg) => {
      const chatStore = useChatStore()
      chatStore.updateConversation(msg.fromId, 1, msg.content, msg.sendTime)
      chatStore.incrementUnread(msg.fromId, 1)
    })
    wsClient.on('group_chat', (msg) => {
      const chatStore = useChatStore()
      chatStore.updateConversation(msg.groupId, 2, msg.content, msg.sendTime, msg.groupName)
      chatStore.incrementUnread(msg.groupId, 2)
    })
    // 简单追踪连接状态
    const checkInterval = setInterval(() => {
      connected.value = wsClient.isConnected
      if (!wsClient.userId) clearInterval(checkInterval)
    }, 1000)
  }

  function disconnect() {
    wsClient.disconnect()
    connected.value = false
  }

  function onMessage(type, callback) {
    wsClient.on(type, callback)
  }

  function offMessage(type, callback) {
    wsClient.off(type, callback)
  }

  return { connected, lastMessage, connect, disconnect, onMessage, offMessage }
})
