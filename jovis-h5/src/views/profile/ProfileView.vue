<template>
  <div class="profile-page">
    <van-nav-bar title="我的" fixed />
    <div class="profile-card">
      <van-image round width="64" height="64" :src="userStore.avatar || profileData.avatar" class="avatar">
        <template #error><van-icon name="user-o" size="32" /></template>
      </van-image>
      <div class="info">
        <h3>{{ profileData.nickname || userStore.userId }}</h3>
        <p class="user-id">ID: {{ userStore.userId }}</p>
        <p class="signature" v-if="profileData.signature">{{ profileData.signature }}</p>
      </div>
    </div>

    <van-cell-group inset style="margin-top: 16px;">
      <van-cell title="编辑资料" is-link @click="router.push('/profile/edit')" icon="edit" />
      <van-cell title="我的群组" is-link icon="friends-o" @click="router.push('/group/my')" />
    </van-cell-group>

    <van-cell-group inset style="margin-top: 16px;">
      <van-cell title="退出登录" @click="handleLogout" icon="revoke" />
    </van-cell-group>

    <TabBar />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog } from 'vant'
import { getProfile } from '@/api/profile'
import { useUserStore } from '@/stores/user'
import { useWebSocketStore } from '@/stores/websocket'
import TabBar from '@/components/TabBar.vue'

const router = useRouter()
const userStore = useUserStore()
const wsStore = useWebSocketStore()
const profileData = ref({})

async function loadProfile() {
  try {
    const res = await getProfile(userStore.userId)
    profileData.value = res.data
    if (res.data.avatar) {
      userStore.setAvatar(res.data.avatar)
    }
  } catch {}
}

function handleLogout() {
  showConfirmDialog({ title: '提示', message: '确定退出登录？' })
    .then(() => {
      wsStore.disconnect()
      userStore.clearUser()
      router.replace('/login')
    })
    .catch(() => {})
}

onMounted(() => { loadProfile() })
</script>

<style scoped lang="scss">
.profile-page {
  min-height: 100%;
  padding-top: 46px;
  padding-bottom: 60px;
  background: #f7f8fa;

  .profile-card {
    display: flex;
    align-items: center;
    padding: 24px 20px;
    background: #fff;
    margin-top: 1px;

    .avatar { flex-shrink: 0; margin-right: 16px; }
    .info {
      h3 { font-size: 18px; color: #333; margin: 0; }
      .user-id { font-size: 13px; color: #999; margin-top: 4px; }
      .signature { font-size: 13px; color: #666; margin-top: 4px; }
    }
  }
}
</style>
