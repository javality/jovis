<template>
  <div class="contacts-page">
    <van-nav-bar title="通讯录" fixed>
      <template #right>
        <van-icon name="add-o" size="20" @click="showAddFriend = true" />
      </template>
    </van-nav-bar>

    <!-- 添加好友弹窗 -->
    <van-popup v-model:show="showAddFriend" position="center" round style="width: 85%; padding: 24px;">
      <h3 style="margin: 0 0 16px; text-align: center;">添加好友</h3>
      <van-field v-model="searchNickname" label="昵称" placeholder="输入对方昵称搜索">
        <template #button>
          <van-button size="small" type="primary" @click="handleSearch" :loading="searchLoading">搜索</van-button>
        </template>
      </van-field>

      <!-- 搜索结果列表 -->
      <div v-if="searchResults.length > 0" class="search-results">
        <van-cell
          v-for="user in searchResults"
          :key="user.userId"
          :title="user.nickname"
          :label="'ID: ' + user.userId"
          clickable
          @click="selectUser(user)"
          :class="{ 'selected-user': selectedUser && selectedUser.userId === user.userId }"
        />
      </div>
      <div v-else-if="searchDone" style="text-align:center; padding: 12px 0; color: #999; font-size: 13px;">未找到匹配用户</div>

      <van-field v-if="selectedUser" v-model="addRemark" label="备注" placeholder="备注（选填）" style="margin-top: 8px;" />

      <div style="margin-top: 16px; display: flex; gap: 12px;">
        <van-button block @click="closeAddPopup">取消</van-button>
        <van-button type="primary" block @click="handleAddFriend" :loading="addLoading" :disabled="!selectedUser">确认添加</van-button>
      </div>
    </van-popup>

    <!-- 搜索好友 -->
    <van-search v-model="filterKeyword" placeholder="搜索好友昵称" shape="round" class="friend-search" />

    <div class="contact-list" v-if="filteredFriends.length > 0">
      <ContactItem
        v-for="item in filteredFriends"
        :key="item.friendId"
        :avatar="item.avatar"
        :nickname="item.nickname"
        :remark="item.remark"
        @click="router.push(`/chat/private/${item.friendId}`)"
      />
    </div>
    <van-empty v-else-if="friendList.length > 0 && filterKeyword" description="未找到匹配的好友" />
    <van-empty v-else-if="friendList.length === 0" description="暂无好友" />
    <TabBar />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getFriendList, addFriend } from '@/api/relation'
import { searchByNickname } from '@/api/account'
import { getProfile } from '@/api/profile'
import { useUserStore } from '@/stores/user'
import { showSuccessToast, showToast } from 'vant'
import ContactItem from '@/components/ContactItem.vue'
import TabBar from '@/components/TabBar.vue'

const router = useRouter()
const userStore = useUserStore()
const friendList = ref([])
const filterKeyword = ref('')

const filteredFriends = computed(() => {
  if (!filterKeyword.value.trim()) return friendList.value
  const keyword = filterKeyword.value.trim().toLowerCase()
  return friendList.value.filter(f => {
    const nickname = (f.nickname || '').toLowerCase()
    const remark = (f.remark || '').toLowerCase()
    return nickname.includes(keyword) || remark.includes(keyword)
  })
})

async function loadFriendList() {
  try {
    const res = await getFriendList(userStore.userId)
    const friends = res.data || []
    const withAvatars = await Promise.allSettled(
      friends.map(async (f) => {
        try {
          const p = await getProfile(f.friendId)
          const data = p.data || {}
          return { ...f, avatar: data.avatar || '', nickname: data.nickname || f.nickname || f.friendId }
        } catch {
          return { ...f, avatar: '', nickname: f.nickname || f.friendId }
        }
      })
    )
    friendList.value = withAvatars.map(r => r.status === 'fulfilled' ? r.value : { ...(r.reason || {}), avatar: '' })
  } catch (e) {
    console.error('加载好友列表失败', e)
  }
}

const showAddFriend = ref(false)
const addLoading = ref(false)
const searchNickname = ref('')
const searchResults = ref([])
const searchLoading = ref(false)
const searchDone = ref(false)
const selectedUser = ref(null)
const addRemark = ref('')

async function handleSearch() {
  if (!searchNickname.value.trim()) return showToast('请输入昵称')
  searchLoading.value = true
  searchDone.value = false
  selectedUser.value = null
  try {
    const res = await searchByNickname(searchNickname.value.trim())
    // 过滤掉自己
    searchResults.value = (res.data || []).filter(u => u.userId !== userStore.userId && !friendList.value.some(f => f.friendId === u.userId))
    searchDone.value = true
    // 如果只有一个结果，自动选中
    if (searchResults.value.length === 1) {
      selectedUser.value = searchResults.value[0]
    }
  } catch {} finally {
    searchLoading.value = false
  }
}

function selectUser(user) {
  selectedUser.value = user
}

function closeAddPopup() {
  showAddFriend.value = false
  searchNickname.value = ''
  searchResults.value = []
  searchDone.value = false
  selectedUser.value = null
  addRemark.value = ''
}

async function handleAddFriend() {
  if (!selectedUser.value) return showToast('请先搜索并选择用户')
  addLoading.value = true
  try {
    await addFriend({
      userId: userStore.userId,
      friendId: selectedUser.value.userId,
      remark: addRemark.value.trim()
    })
    showSuccessToast('添加成功')
    closeAddPopup()
    loadFriendList()
  } catch {} finally {
    addLoading.value = false
  }
}

onMounted(() => {
  loadFriendList()
})
</script>

<style scoped lang="scss">
.contacts-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-top: 46px;

  .friend-search {
    padding: 8px 12px;
  }

  .contact-list {
    padding-bottom: 60px;
  }
}

.search-results {
  max-height: 180px;
  overflow-y: auto;
  margin-top: 8px;
  border: 1px solid #eee;
  border-radius: 6px;
}

.selected-user {
  background: #e8f4ff;
}
</style>
