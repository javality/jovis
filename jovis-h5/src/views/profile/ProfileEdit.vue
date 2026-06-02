<template>
  <div class="profile-edit-page">
    <van-nav-bar title="编辑资料" left-arrow @click-left="router.back()" fixed placeholder>
      <template #right>
        <span @click="handleSave" style="color: #1989fa;">保存</span>
      </template>
    </van-nav-bar>

    <!-- 头像上传 -->
    <div class="avatar-upload">
      <van-image round width="72" height="72" :src="form.avatar" @click="triggerAvatarUpload">
        <template #error>
          <div class="avatar-placeholder"><van-icon name="camera-o" size="28" color="#999" /></div>
        </template>
        <template #loading>
          <div class="avatar-placeholder"><van-icon name="camera-o" size="28" color="#999" /></div>
        </template>
      </van-image>
      <span class="upload-hint">点击更换头像</span>
      <input ref="avatarInputRef" type="file" accept="image/*" style="display:none" @change="onAvatarSelected" />
    </div>

    <van-cell-group inset style="margin-top: 16px;">
      <van-field v-model="form.nickname" label="昵称" placeholder="请输入昵称" />
      <van-field v-model="form.signature" label="签名" placeholder="请输入个性签名" />
      <van-field v-model="form.email" label="邮箱" placeholder="请输入邮箱" />
      <van-field v-model="form.phone" label="手机" placeholder="请输入手机号" />
      <van-cell title="性别" :value="genderText" is-link @click="showGenderPicker = true" />
    </van-cell-group>

    <van-popup v-model:show="showGenderPicker" position="bottom" round>
      <van-picker
        :columns="genderColumns"
        @confirm="onGenderConfirm"
        @cancel="showGenderPicker = false"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showToast, showLoadingToast, closeToast } from 'vant'
import { getProfile, setProfile } from '@/api/profile'
import { uploadImage } from '@/api/file'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const showGenderPicker = ref(false)

const form = ref({
  nickname: '',
  signature: '',
  email: '',
  phone: '',
  gender: 0,
  avatar: ''
})

const avatarInputRef = ref(null)

function triggerAvatarUpload() {
  avatarInputRef.value.click()
}

async function onAvatarSelected(e) {
  const file = e.target.files[0]
  if (!file) return
  e.target.value = ''
  showLoadingToast({ message: '上传中...', forbidClick: true })
  try {
    const res = await uploadImage(file)
    if (res.data.code === 0) {
      form.value.avatar = res.data.data.url
      showSuccessToast('头像上传成功')
    } else {
      showToast('上传失败')
    }
  } catch {
    showToast('上传失败')
  } finally {
    closeToast()
  }
}

const genderColumns = [
  { text: '未知', value: 0 },
  { text: '男', value: 1 },
  { text: '女', value: 2 }
]

const genderText = computed(() => {
  const item = genderColumns.find(c => c.value === form.value.gender)
  return item ? item.text : '未知'
})

function onGenderConfirm({ selectedOptions }) {
  form.value.gender = selectedOptions[0].value
  showGenderPicker.value = false
}

async function loadProfile() {
  try {
    const res = await getProfile(userStore.userId)
    const data = res.data
    form.value.nickname = data.nickname || ''
    form.value.signature = data.signature || ''
    form.value.email = data.email || ''
    form.value.phone = data.phone || ''
    form.value.gender = data.gender || 0
    form.value.avatar = data.avatar || ''
  } catch {}
}

async function handleSave() {
  if (!form.value.nickname) return showToast('昵称不能为空')
  try {
    await setProfile({
      userId: userStore.userId,
      ...form.value
    })
    userStore.setAvatar(form.value.avatar)
    userStore.setUser(userStore.userId, form.value.nickname, form.value.avatar)
    showSuccessToast('保存成功')
    router.back()
  } catch {}
}

onMounted(() => { loadProfile() })
</script>

<style scoped lang="scss">
.profile-edit-page {
  min-height: 100%;
  background: #f7f8fa;
}

.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 0 16px;
  background: #fff;

  .van-image {
    cursor: pointer;
    border: 2px dashed #ddd;
    border-radius: 50%;
  }

  .avatar-placeholder {
    width: 72px;
    height: 72px;
    border-radius: 50%;
    background: #f5f5f5;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .upload-hint {
    font-size: 12px;
    color: #999;
    margin-top: 8px;
  }
}
</style>
