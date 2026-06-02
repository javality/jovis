<template>
  <div class="my-groups-page">
    <van-nav-bar title="我的群组" left-arrow @click-left="router.back()" fixed placeholder />
    <van-pull-refresh v-model="refreshing" @refresh="loadGroups">
      <div v-if="loading && groups.length === 0" style="padding: 40px 0; text-align: center;">
        <van-loading size="24" />
      </div>
      <van-empty v-else-if="!loading && groups.length === 0" description="暂未加入任何群组" />
      <van-cell-group v-else>
        <van-cell
          v-for="g in groups"
          :key="g.groupId"
          :title="g.name || g.groupId"
          :label="g.memberCount ? g.memberCount + '人' : ''"
          is-link
          @click="enterGroup(g.groupId)"
        >
          <template #icon>
            <van-icon name="friends-o" size="24" style="margin-right: 12px; color: #1989fa;" />
          </template>
        </van-cell>
      </van-cell-group>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getUserGroups } from '@/api/group'

const router = useRouter()
const userStore = useUserStore()

const groups = ref([])
const loading = ref(false)
const refreshing = ref(false)

async function loadGroups() {
  loading.value = true
  try {
    const res = await getUserGroups(userStore.userId)
    groups.value = res.data || []
  } catch (e) {
    console.error('加载群组列表失败', e)
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function enterGroup(groupId) {
  router.push(`/chat/group/${groupId}`)
}

onMounted(() => { loadGroups() })
</script>

<style scoped lang="scss">
.my-groups-page {
  min-height: 100vh;
  background: #f7f8fa;
}
</style>
