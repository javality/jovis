<template>
  <div class="create-group-page">
    <van-nav-bar title="创建群聊" left-arrow @click-left="router.back()" fixed placeholder>
      <template #right>
        <span @click="handleCreate" style="color: #1989fa;">完成</span>
      </template>
    </van-nav-bar>

    <van-cell-group inset style="margin-top: 16px;">
      <van-field v-model="groupName" label="群名称" placeholder="请输入群名称" />
    </van-cell-group>

    <div class="section-title">选择好友</div>

    <van-checkbox-group v-model="selectedFriends">
      <van-cell-group inset>
        <van-cell
          v-for="friend in friendList"
          :key="friend.friendId"
          :title="friend.nickname || friend.friendId"
          clickable
          @click="toggleFriend(friend.friendId)"
        >
          <template #right-icon>
            <van-checkbox :name="friend.friendId" shape="square" />
          </template>
        </van-cell>
      </van-cell-group>
    </van-checkbox-group>

    <van-empty v-if="friendList.length === 0" description="暂无好友" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import { getFriendList } from '@/api/relation'
import { createGroup } from '@/api/group'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const groupName = ref('')
const friendList = ref([])
const selectedFriends = ref([])

function toggleFriend(friendId) {
  const idx = selectedFriends.value.indexOf(friendId)
  if (idx >= 0) {
    selectedFriends.value.splice(idx, 1)
  } else {
    selectedFriends.value.push(friendId)
  }
}

async function loadFriends() {
  try {
    const res = await getFriendList(userStore.userId)
    friendList.value = res.data || []
  } catch {}
}

async function handleCreate() {
  if (!groupName.value.trim()) return showToast('请输入群名称')
  if (selectedFriends.value.length === 0) return showToast('请至少选择一个好友')
  try {
    const res = await createGroup({
      name: groupName.value.trim(),
      ownerId: userStore.userId,
      memberList: selectedFriends.value,
      maxMember: 200
    })
    showSuccessToast('创建成功')
    // 先跳回会话列表（触发 onActivated 刷新），再进入群聊
    await router.replace('/conversation')
    router.push(`/chat/group/${res.data.groupId}`)
  } catch {}
}

onMounted(() => { loadFriends() })
</script>

<style scoped lang="scss">
.create-group-page {
  min-height: 100%;
  background: #f7f8fa;

  .section-title {
    padding: 12px 16px 8px;
    font-size: 14px;
    color: #999;
  }
}
</style>
