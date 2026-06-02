<template>
  <van-tabbar v-model="active" route>
    <van-tabbar-item to="/conversation" icon="chat-o" :badge="totalUnread > 0 ? totalUnread : ''">会话</van-tabbar-item>
    <van-tabbar-item to="/contacts" icon="friends-o">通讯录</van-tabbar-item>
    <van-tabbar-item to="/profile" icon="user-o">我的</van-tabbar-item>
  </van-tabbar>
</template>

<script setup>
import { ref } from 'vue'
import { useChatStore } from '@/stores/chat'
import { storeToRefs } from 'pinia'

const active = ref(0)
const chatStore = useChatStore()
const { totalUnread } = storeToRefs(chatStore)
</script>
