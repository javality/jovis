<template>
  <div class="login-page">
    <div class="login-header">
      <h1>Jovis IM</h1>
      <p>即时通讯</p>
    </div>
    <van-tabs v-model:active="activeTab">
      <van-tab title="登录">
        <van-cell-group inset>
          <van-field v-model="loginForm.userId" label="账号" placeholder="请输入用户ID" />
        </van-cell-group>
        <div class="btn-wrap">
          <van-button type="primary" block round @click="handleLogin" :loading="loginLoading">登录</van-button>
        </div>
      </van-tab>
      <van-tab title="注册">
        <van-cell-group inset>
          <van-field v-model="registerForm.userId" label="账号" placeholder="请输入用户ID" />
          <van-field v-model="registerForm.nickname" label="昵称" placeholder="请输入昵称" />
        </van-cell-group>
        <div class="btn-wrap">
          <van-button type="primary" block round @click="handleRegister" :loading="registerLoading">注册</van-button>
        </div>
      </van-tab>
    </van-tabs>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import { getAccount, importAccount } from '@/api/account'
import { getProfile } from '@/api/profile'
import { useUserStore } from '@/stores/user'
import { useWebSocketStore } from '@/stores/websocket'

const router = useRouter()
const activeTab = ref(0)
const loginLoading = ref(false)
const registerLoading = ref(false)

const loginForm = reactive({ userId: '' })
const registerForm = reactive({ userId: '', nickname: '' })

async function handleLogin() {
  if (!loginForm.userId) return showToast('请输入用户ID')
  loginLoading.value = true
  try {
    const res = await getAccount(loginForm.userId)
    if (!res.data || !res.data.userId) {
      showToast('用户不存在')
      return
    }
    const userStore = useUserStore()
    userStore.setUser(res.data.userId, res.data.nickname)
    // 加载用户头像
    try {
      const profileRes = await getProfile(res.data.userId)
      if (profileRes.data && profileRes.data.avatar) {
        userStore.setAvatar(profileRes.data.avatar)
      }
    } catch {}
    try {
      const wsStore = useWebSocketStore()
      wsStore.connect(res.data.userId)
    } catch {}
    router.push('/conversation')
  } catch (e) {
    console.error('登录失败', e)
  } finally {
    loginLoading.value = false
  }
}

async function handleRegister() {
  if (!registerForm.userId || !registerForm.nickname) return showToast('请填写完整')
  registerLoading.value = true
  try {
    await importAccount({ userId: registerForm.userId, nickname: registerForm.nickname })
    showSuccessToast('注册成功')
    activeTab.value = 0
    loginForm.userId = registerForm.userId
  } catch (e) {
    // 错误已由拦截器处理
  } finally {
    registerLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  height: 100%;
  padding: 60px 20px 0;
  background: #fff;

  .login-header {
    text-align: center;
    margin-bottom: 40px;
    h1 { font-size: 28px; color: #1989fa; }
    p { font-size: 14px; color: #999; margin-top: 8px; }
  }

  .btn-wrap {
    padding: 20px 16px;
  }
}
</style>
