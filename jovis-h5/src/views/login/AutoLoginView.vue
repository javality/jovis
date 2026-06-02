<template>
  <div class="auto-login-page">
    <van-loading size="36" vertical>
      <template v-if="!errorMsg">正在登录...</template>
      <template v-else>
        <p style="color: #ee0a24; margin-top: 12px;">{{ errorMsg }}</p>
        <van-button size="small" style="margin-top: 12px;" @click="router.push('/login')">手动登录</van-button>
      </template>
    </van-loading>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAccount } from '@/api/account'
import { getProfile } from '@/api/profile'
import { useUserStore } from '@/stores/user'
import { useWebSocketStore } from '@/stores/websocket'

const route = useRoute()
const router = useRouter()
const errorMsg = ref('')

onMounted(async () => {
  const userId = route.query.userId
  if (!userId) {
    errorMsg.value = '缺少 userId 参数'
    return
  }

  try {
    const res = await getAccount(userId)
    const userStore = useUserStore()
    userStore.setUser(res.data.userId, res.data.nickname)
    // 加载用户头像
    try {
      const profileRes = await getProfile(res.data.userId)
      if (profileRes.data && profileRes.data.avatar) {
        userStore.setAvatar(profileRes.data.avatar)
      }
    } catch {}
    const wsStore = useWebSocketStore()
    wsStore.connect(res.data.userId)
    // 跳转到会话列表
    router.replace('/conversation')
  } catch (e) {
    errorMsg.value = '自动登录失败，用户不存在或网络异常'
  }
})
</script>

<style scoped lang="scss">
.auto-login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f7f8fa;
}
</style>
