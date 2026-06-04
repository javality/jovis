<template>
  <div class="message-item" :class="{ 'is-self': isSelf }" style="position:relative;">
    <van-image round width="36" height="36" :src="senderAvatar" class="msg-avatar">
      <template #error><van-icon name="user-o" size="18" /></template>
      <template #loading><van-icon name="user-o" size="18" /></template>
    </van-image>
    <div class="msg-body">
      <span class="msg-sender" v-if="!isSelf && showSender">{{ senderName }}</span>
      <div class="msg-bubble" :class="{ 'self-bubble': isSelf }"
           @touchstart="onTouchStart"
           @touchend="onTouchEnd"
           @touchmove="onTouchCancel"
           @contextmenu.prevent="onLongPress">
        <template v-if="status === 1">
          <span class="revoked-text">消息已撤回</span>
        </template>
        <template v-else-if="msgType === 2">
          <!-- 图片消息 -->
          <van-image :src="extraData.imageUrl || content" width="160" radius="8" fit="cover" @click="previewImage = true" style="cursor:pointer;" />
        </template>
        <template v-else-if="msgType === 4">
          <!-- 音频消息 -->
          <div class="audio-msg" @click="toggleAudio" style="cursor:pointer;">
            <van-icon :name="isPlaying ? 'pause-circle-o' : 'play-circle-o'" size="22" :color="isSelf ? '#333' : '#1989fa'" />
            <span>{{ extraData.duration ? extraData.duration + '"' : '语音' }}</span>
          </div>
        </template>
        <template v-else-if="msgType === 8">
          <!-- 视频消息 -->
          <div v-if="extraData.uploading" class="video-msg uploading">
            <van-loading size="20" />
            <span>视频上传中...</span>
          </div>
          <div v-else class="video-msg" @click="showVideoPlayer = true" style="cursor:pointer;">
            <van-icon name="play-circle-o" size="36" color="#fff" class="video-play-icon" />
            <video :src="extraData.videoUrl" class="video-thumb" preload="metadata"></video>
          </div>
        </template>
        <template v-else-if="msgType === 6">
          <!-- 定位消息 -->
          <div class="location-msg" @click="copyLocation" style="cursor:pointer;">
            <van-icon name="location-o" size="16" color="#1989fa" />
            <div class="location-info">
              <span class="poi-name">{{ extraData.poiName || '位置' }}</span>
              <span class="address">{{ extraData.address }}</span>
              <span class="copy-hint">点击复制地址</span>
            </div>
          </div>
        </template>
        <template v-else-if="msgType === 7">
          <!-- 分享消息 -->
          <div class="share-msg">
            <div class="share-content">
              <span class="share-title">{{ extraData.shareTitle }}</span>
              <span class="share-desc">{{ extraData.shareDesc }}</span>
            </div>
            <van-image v-if="extraData.shareThumbUrl" :src="extraData.shareThumbUrl" width="48" height="48" radius="4" />
          </div>
        </template>
        <template v-else>
          <span class="msg-content">{{ content }}</span>
        </template>
      </div>
      <span class="msg-time">{{ formatTime(sendTime) }}</span>
    </div>

    <!-- 撤回菜单 -->
    <div v-if="showRevokeMenu" class="revoke-menu" @click="handleRevoke">
      <span>撤回</span>
    </div>

    <!-- 图片预览遮罩 -->
    <teleport to="body">
      <div v-if="previewImage" class="image-preview-overlay" @click="previewImage = false">
        <img :src="extraData.imageUrl || content" class="preview-img" />
      </div>
    </teleport>

    <!-- 视频播放器遮罩 -->
    <teleport to="body">
      <div v-if="showVideoPlayer" class="video-player-overlay" @click.self="showVideoPlayer = false">
        <video :src="extraData.videoUrl" controls autoplay class="video-player" @ended="showVideoPlayer = false"></video>
        <van-icon name="cross" size="28" color="#fff" class="video-close-btn" @click="showVideoPlayer = false" />
      </div>
    </teleport>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'

const props = defineProps({
  isSelf: { type: Boolean, default: false },
  content: { type: String, default: '' },
  senderName: { type: String, default: '' },
  senderAvatar: { type: String, default: '' },
  sendTime: { type: String, default: '' },
  status: { type: Number, default: 0 },
  showSender: { type: Boolean, default: false },
  msgType: { type: Number, default: 1 },
  extra: { type: String, default: '' },
  msgId: { type: [String, Number], default: '' }
})

const emit = defineEmits(['revoke'])

// 撤回菜单
const showRevokeMenu = ref(false)
const previewImage = ref(false)
const showVideoPlayer = ref(false)
let longPressTimer = null

function onTouchStart() {
  longPressTimer = setTimeout(() => {
    onLongPress()
  }, 600)
}

function onTouchEnd() {
  clearTimeout(longPressTimer)
}

function onTouchCancel() {
  clearTimeout(longPressTimer)
}

function onLongPress() {
  // 只有自己发的、未撤回的、且在2分钟内的消息才可撤回
  if (!props.isSelf || props.status === 1) return
  if (!canRevoke()) {
    showCopiedTip('发送超过2分钟，无法撤回')
    return
  }
  showRevokeMenu.value = true
  // 点击其他区域关闭菜单
  setTimeout(() => {
    document.addEventListener('click', closeRevokeMenu, { once: true })
  }, 0)
}

function closeRevokeMenu() {
  showRevokeMenu.value = false
}

function canRevoke() {
  // 如果没有sendTime，说明是刚发送的消息，允许撤回
  if (!props.sendTime) return true
  let sendDate
  if (Array.isArray(props.sendTime)) {
    sendDate = new Date(props.sendTime[0], props.sendTime[1] - 1, props.sendTime[2], props.sendTime[3] || 0, props.sendTime[4] || 0, props.sendTime[5] || 0)
  } else if (typeof props.sendTime === 'string') {
    sendDate = new Date(props.sendTime.replace(/-/g, '/').replace('T', ' '))
  } else {
    sendDate = new Date(props.sendTime)
  }
  // 解析失败则允许撤回
  if (isNaN(sendDate.getTime())) return true
  const diff = Date.now() - sendDate.getTime()
  // 差值为负数（服务器时间超前）也允许撤回
  if (diff < 0) return true
  return diff <= 2 * 60 * 1000
}

function handleRevoke() {
  showRevokeMenu.value = false
  emit('revoke', props.msgId)
}

const extraData = computed(() => {
  if (!props.extra) return {}
  try { return JSON.parse(props.extra) } catch { return {} }
})

// 音频播放
const isPlaying = ref(false)
let audioInstance = null

function toggleAudio() {
  const url = extraData.value.audioUrl
  if (!url) return

  // 当前正在播放——暂停
  if (isPlaying.value && audioInstance) {
    audioInstance.pause()
    isPlaying.value = false
    return
  }

  // 重新创建，避免缓存问题
  if (audioInstance) {
    audioInstance.pause()
    audioInstance = null
  }

  audioInstance = new Audio(url)
  audioInstance.onplay = () => { isPlaying.value = true }
  audioInstance.onpause = () => { isPlaying.value = false }
  audioInstance.onended = () => { isPlaying.value = false }
  audioInstance.onerror = () => {
    isPlaying.value = false
    showCopiedTip('播放失败，请重试')
  }
  audioInstance.play().catch(() => {
    isPlaying.value = false
    showCopiedTip('播放失败')
  })
}

function showCopiedTip(text = '详细地址已复制') {
  const el = document.createElement('div')
  el.textContent = text
  el.style.cssText = [
    'position:fixed', 'top:60px', 'left:50%', 'transform:translateX(-50%)',
    'background:rgba(0,0,0,0.7)', 'color:#fff', 'padding:8px 20px',
    'border-radius:20px', 'font-size:14px', 'z-index:99999',
    'white-space:nowrap', 'pointer-events:none'
  ].join(';')
  document.body.appendChild(el)
  setTimeout(() => el.parentNode && el.parentNode.removeChild(el), 2000)
}

function copyLocation() {
  const poi = extraData.value.poiName || ''
  const addr = extraData.value.address || ''
  const text = [poi, addr].filter(Boolean).join(' ')
  if (!text) return
  if (navigator.clipboard) {
    navigator.clipboard.writeText(text).then(() => {
      showCopiedTip()
    }).catch(() => fallbackCopy(text))
  } else {
    fallbackCopy(text)
  }
}

function fallbackCopy(text) {
  const ta = document.createElement('textarea')
  ta.value = text
  ta.style.position = 'fixed'
  ta.style.opacity = '0'
  document.body.appendChild(ta)
  ta.select()
  document.execCommand('copy')
  document.body.removeChild(ta)
  showCopiedTip()
}

function formatTime(time) {
  if (!time) return ''
  let date
  if (Array.isArray(time)) {
    // 兼容后端 LocalDateTime 序列化为数组: [year, month, day, hour, minute, second, ...]
    // 注意 JS 月份从0开始，后端月份从1开始
    date = new Date(time[0], time[1] - 1, time[2], time[3] || 0, time[4] || 0, time[5] || 0)
  } else if (typeof time === 'string') {
    // 兼容 "yyyy-MM-dd HH:mm:ss" 和 ISO 格式
    date = new Date(time.replace(/-/g, '/'))
  } else {
    date = new Date(time)
  }
  if (isNaN(date.getTime())) return ''
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}
</script>

<style scoped lang="scss">
.message-item {
  display: flex;
  padding: 8px 12px;
  align-items: flex-start;

  &.is-self {
    flex-direction: row-reverse;
    .msg-body { align-items: flex-end; }
  }

  .msg-avatar { flex-shrink: 0; margin: 0 8px; }

  .msg-body {
    display: flex;
    flex-direction: column;
    max-width: 70%;

    .msg-sender { font-size: 12px; color: #999; margin-bottom: 2px; }

    .msg-bubble {
      padding: 10px 14px;
      border-radius: 12px;
      background: #fff;
      word-break: break-word;
      box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);

      &.self-bubble { background: #95ec69; }

      .revoked-text { font-size: 13px; color: #999; font-style: italic; }
      .msg-content { font-size: 15px; color: #333; line-height: 1.5; }
    }

    .msg-time { font-size: 10px; color: #ccc; margin-top: 3px; opacity: 0.7; }
  }
}

.revoke-menu {
  position: absolute;
  top: -36px;
  left: 50%;
  transform: translateX(-50%);
  background: #333;
  color: #fff;
  padding: 6px 16px;
  border-radius: 6px;
  font-size: 13px;
  white-space: nowrap;
  z-index: 100;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.2);
  &::after {
    content: '';
    position: absolute;
    bottom: -6px;
    left: 50%;
    transform: translateX(-50%);
    width: 0;
    height: 0;
    border-left: 6px solid transparent;
    border-right: 6px solid transparent;
    border-top: 6px solid #333;
  }
}

.audio-msg {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 80px;
  span { font-size: 14px; }
  &:active { opacity: 0.7; }
}

.location-msg {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  min-width: 140px;
  .location-info {
    display: flex;
    flex-direction: column;
    .poi-name { font-size: 14px; color: #333; font-weight: 500; }
    .address { font-size: 12px; color: #666; margin-top: 2px; }
    .copy-hint { font-size: 11px; color: #1989fa; margin-top: 4px; }
  }
}

.share-msg {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 180px;
  .share-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    .share-title { font-size: 14px; color: #333; font-weight: 500; }
    .share-desc { font-size: 12px; color: #999; margin-top: 2px; }
  }
}
</style>

<style lang="scss">
.image-preview-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.9);
  z-index: 99999;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;

  .preview-img {
    max-width: 92%;
    max-height: 85vh;
    object-fit: contain;
    border-radius: 4px;
  }
}

.video-msg {
  position: relative;
  width: 180px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  background: #000;
  display: flex;
  align-items: center;
  justify-content: center;

  &.uploading {
    background: #f5f5f5;
    flex-direction: column;
    gap: 8px;
    span { font-size: 12px; color: #999; }
  }

  .video-thumb {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .video-play-icon {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    z-index: 2;
    opacity: 0.85;
  }
}

.video-player-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.95);
  z-index: 99999;
  display: flex;
  align-items: center;
  justify-content: center;

  .video-player {
    max-width: 94%;
    max-height: 80vh;
    border-radius: 8px;
  }

  .video-close-btn {
    position: absolute;
    top: 20px;
    right: 20px;
    cursor: pointer;
  }
}
</style>
