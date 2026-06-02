<template>
  <div class="conversation-page">
    <van-nav-bar title="会话" fixed>
      <template #right>
        <van-icon name="plus" size="20" @click="router.push('/group/create')" />
      </template>
    </van-nav-bar>
    <van-pull-refresh v-model="refreshing" @refresh="onPullRefresh">
      <div class="conversation-list" v-if="conversations.length > 0">
        <van-swipe-cell v-for="item in conversations" :key="item.contactId + '_' + item.contactType">
          <ConversationItem
            :avatar="item.avatar || ''"
            :name="item.nickname || item.contactId"
            :last-msg-content="item.lastMsgContent"
            :last-msg-time="item.lastMsgTime"
            :unread="chatStore.getUnread(item.contactId, item.contactType)"
            :is-group="item.contactType === 2"
            @click="goChat(item)"
          />
          <template #right>
            <van-button square type="danger" text="删除" @click="handleDelete(item)" style="height: 100%;" />
          </template>
        </van-swipe-cell>
      </div>
      <van-empty v-else description="暂无会话" />
    </van-pull-refresh>
    <TabBar />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onActivated, onDeactivated } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog } from 'vant'
import { getRecentContactList, deleteRecentContact } from '@/api/recentContact'
import { useUserStore } from '@/stores/user'
import { useChatStore } from '@/stores/chat'
import { useWebSocketStore } from '@/stores/websocket'
import ConversationItem from '@/components/ConversationItem.vue'
import TabBar from '@/components/TabBar.vue'

defineOptions({ name: 'ConversationView' })

const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()
const wsStore = useWebSocketStore()

const refreshing = ref(false)
const conversations = computed(() => chatStore.conversations)

async function loadConversations() {
  try {
    const res = await getRecentContactList(userStore.userId)
    chatStore.setConversations(res.data || [])
  } catch (e) {
    console.error('加载会话列表失败', e)
  }
}

async function onPullRefresh() {
  await loadConversations()
  refreshing.value = false
}

function goChat(item) {
  const type = item.contactType === 1 ? 'private' : 'group'
  chatStore.clearUnread(item.contactId, item.contactType)
  router.push(`/chat/${type}/${item.contactId}`)
}

async function handleDelete(item) {
  try {
    await showConfirmDialog({ title: '提示', message: '确定删除该会话？' })
    await deleteRecentContact(userStore.userId, item.contactId, item.contactType)
    chatStore.setConversations(
      chatStore.conversations.filter(c => !(c.contactId === item.contactId && c.contactType === item.contactType))
    )
  } catch {
    // 用户取消
  }
}

onMounted(() => {
  // 全局消息监听已在wsStore中处理
})

onActivated(() => {
  loadConversations()
})

onDeactivated(() => {
  // no-op
})
</script>

<style scoped lang="scss">
.conversation-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-top: 46px;

  .conversation-list {
    padding-bottom: 60px;
  }
}
</style>
