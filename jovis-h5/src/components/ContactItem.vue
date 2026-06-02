<template>
  <div class="contact-item" @click="$emit('click')">
    <van-image round width="44" height="44" :src="avatar" class="avatar">
      <template #error><van-icon name="user-o" size="22" /></template>
      <template #loading><van-icon name="user-o" size="22" /></template>
    </van-image>
    <div class="info">
      <span class="nickname">{{ nickname }}</span>
      <span class="remark" v-if="remark">（{{ remark }}）</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  avatar: { type: String, default: '' },
  nickname: { type: String, default: '' },
  remark: { type: String, default: '' }
})
defineEmits(['click'])
</script>

<style scoped lang="scss">
.contact-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fff;
  border-bottom: 1px solid #f5f5f5;

  .avatar { flex-shrink: 0; margin-right: 12px; }
  .info {
    .nickname { font-size: 15px; color: #333; }
    .remark { font-size: 13px; color: #999; }
  }
}
</style>
