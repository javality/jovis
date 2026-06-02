import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useChatStore = defineStore('chat', () => {
  // 消息缓存: key为 "private_userId" 或 "group_groupId", value为消息数组
  const messageMap = ref({})
  // 会话列表
  const conversations = ref([])
  // 未读计数: key为 "contactType_contactId" => count
  const unreadMap = ref({})
  // 当前正在查看的聊天key（进入聊天页时设置）
  const currentChatKey = ref('')

  // 总未读数（用于TabBar角标）
  const totalUnread = computed(() => {
    return Object.values(unreadMap.value).reduce((sum, n) => sum + n, 0)
  })

  function addMessage(chatKey, message) {
    if (!messageMap.value[chatKey]) {
      messageMap.value[chatKey] = []
    }
    // 去重
    const exists = messageMap.value[chatKey].find(m => m.msgId === message.msgId)
    if (!exists) {
      messageMap.value[chatKey].push(message)
    }
  }

  function setMessages(chatKey, messages) {
    messageMap.value[chatKey] = messages
  }

  function getMessages(chatKey) {
    return messageMap.value[chatKey] || []
  }

  function setConversations(list) {
    conversations.value = list
  }

  function updateConversation(contactId, contactType, lastMsgContent, lastMsgTime, nickname) {
    const idx = conversations.value.findIndex(
      c => c.contactId === contactId && c.contactType === contactType
    )
    if (idx >= 0) {
      conversations.value[idx].lastMsgContent = lastMsgContent
      conversations.value[idx].lastMsgTime = lastMsgTime
      if (nickname) conversations.value[idx].nickname = nickname
      // 移到顶部
      const item = conversations.value.splice(idx, 1)[0]
      conversations.value.unshift(item)
    } else {
      // 如果会话列表中没有该会话，添加到顶部
      conversations.value.unshift({
        contactId,
        contactType,
        lastMsgContent,
        lastMsgTime,
        nickname: nickname || contactId
      })
    }
  }

  // 增加未读
  function incrementUnread(contactId, contactType) {
    const key = `${contactType}_${contactId}`
    // 如果当前正在查看该聊天，不计未读
    const chatKey = contactType === 1 ? `private_${contactId}` : `group_${contactId}`
    if (currentChatKey.value === chatKey) return
    unreadMap.value[key] = (unreadMap.value[key] || 0) + 1
  }

  // 清除某个会话的未读
  function clearUnread(contactId, contactType) {
    const key = `${contactType}_${contactId}`
    delete unreadMap.value[key]
  }

  // 获取某个会话的未读数
  function getUnread(contactId, contactType) {
    const key = `${contactType}_${contactId}`
    return unreadMap.value[key] || 0
  }

  // 设置当前正在查看的聊天
  function setCurrentChat(chatKey) {
    currentChatKey.value = chatKey
  }

  return {
    messageMap, conversations, unreadMap, totalUnread, currentChatKey,
    addMessage, setMessages, getMessages, setConversations, updateConversation,
    incrementUnread, clearUnread, getUnread, setCurrentChat
  }
})
