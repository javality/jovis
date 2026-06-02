<template>
  <div class="conversation-item" @click="$emit('click')">
    <div class="avatar-wrapper">
      <van-badge :content="unread > 0 ? (unread > 99 ? '99+' : unread) : ''" :show-zero="false">
        <van-image round width="48" height="48" :src="avatar" class="avatar">
          <template #error><van-icon :name="isGroup ? 'friends-o' : 'user-o'" size="24" /></template>
        </van-image>
      </van-badge>
      <span v-if="isGroup" class="group-tag">群</span>
    </div>
    <div class="content">
      <div class="top-row">
        <span class="name">{{ name }}</span>
        <span class="time">{{ formatTime(lastMsgTime) }}</span>
      </div>
      <div class="bottom-row">
        <span class="msg">{{ lastMsgContent || '' }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  avatar: { type: String, default: '' },
  name: { type: String, default: '' },
  lastMsgContent: { type: String, default: '' },
  lastMsgTime: { type: String, default: '' },
  unread: { type: Number, default: 0 },
  isGroup: { type: Boolean, default: false }
})
defineEmits(['click'])

function formatTime(time) {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const isToday = date.toDateString() === now.toDateString()
  if (isToday) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return `${date.getMonth() + 1}/${date.getDate()}`
}
</script>

<style scoped lang="scss">
.conversation-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #f5f5f5;

  .avatar-wrapper {
    position: relative;
    flex-shrink: 0;
    margin-right: 12px;

    .group-tag {
      position: absolute;
      top: -2px;
      left: -2px;
      font-size: 9px;
      background: #1989fa;
      color: #fff;
      padding: 1px 3px;
      border-radius: 3px;
      line-height: 1;
      z-index: 1;
    }
  }

  .content {
    flex: 1;
    overflow: hidden;

    .top-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      .name { font-size: 16px; color: #333; font-weight: 500; }
      .time { font-size: 12px; color: #999; }
    }

    .bottom-row {
      margin-top: 4px;
      .msg { font-size: 13px; color: #999; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; display: block; }
    }
  }
}
</style>
