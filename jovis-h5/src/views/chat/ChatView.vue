<template>
  <div class="chat-page">
    <van-nav-bar :title="chatTitle" left-arrow @click-left="router.back()" fixed placeholder>
      <template #right v-if="chatType === 'group'">
        <van-icon name="friends-o" size="20" @click="showMembers = true" />
      </template>
    </van-nav-bar>
    <div class="message-list" ref="messageListRef" @scroll="handleScroll">
      <van-loading v-if="loadingMore" class="loading-more" />
      <MessageItem
        v-for="msg in messages"
        :key="msg.msgId"
        :is-self="msg.fromId === userStore.userId"
        :content="msg.content"
        :sender-name="msg.senderName || msg.fromId"
        :sender-avatar="msg.fromId === userStore.userId ? (userStore.avatar || '') : (chatType === 'group' ? (avatarMap[msg.fromId] || '') : oppositeAvatar)"
        :send-time="msg.sendTime"
        :status="msg.status"
        :show-sender="chatType === 'group'"
        :msg-type="msg.msgType || 1"
        :extra="msg.extra || ''"
        :msg-id="msg.msgId"
        @revoke="handleRevokeMsg"
      />
    </div>
    <div class="chat-input">
      <!-- 文字输入框 -->
      <van-field v-model="inputText" placeholder="输入消息..." @keyup.enter="handleSend">
        <template #left-icon>
          <van-icon name="add-o" size="22" class="toggle-actions-btn" @click="showActions = !showActions" />
        </template>
        <template #button>
          <van-button size="small" type="primary" @click="handleSend" :disabled="!inputText.trim()">发送</van-button>
        </template>
      </van-field>
      <!-- 功能面板 -->
      <div v-show="showActions" class="action-panel">
        <div class="action-grid">
          <div class="action-item" @click="triggerImageUpload">
            <div class="action-icon-wrapper"><van-icon name="photo-o" size="24" /></div>
            <span>图片</span>
          </div>
          <div class="action-item" @click="triggerVideoUpload">
            <div class="action-icon-wrapper"><van-icon name="video-o" size="24" /></div>
            <span>视频</span>
          </div>
          <div class="action-item" @click="openLocationForm">
            <div class="action-icon-wrapper"><van-icon name="location-o" size="24" /></div>
            <span>定位</span>
          </div>
          <div class="action-item" @click="showShareForm = true">
            <div class="action-icon-wrapper"><van-icon name="share-o" size="24" /></div>
            <span>分享</span>
          </div>
        </div>
        <button class="hold-talk-btn"
          @touchstart.prevent="onRecordTouchStart"
          @touchmove.prevent="onRecordTouchMove"
          @touchend.prevent="onRecordTouchEnd"
          @mousedown="onRecordMouseDown"
          @mouseup="onRecordMouseUp"
          @mouseleave="onRecordMouseUp"
        >🎤 按住 说话</button>
      </div>
      <!-- 隐藏的文件input -->
      <input ref="imageInputRef" type="file" accept="image/*" style="display:none" @change="onImageSelected" />
      <input ref="videoInputRef" type="file" accept="video/*" style="display:none" @change="onVideoSelected" />
    </div>

    <!-- 录音遮罩 -->
    <div v-if="isRecording" class="recording-overlay">
      <div class="recording-content">
        <van-icon name="mic" class="recording-icon" :class="{ cancel: isCancelling }" />
        <div class="recording-time">{{ String(recordingSeconds).padStart(2, '0') }}"</div>
        <div class="recording-hint" :class="{ cancel: isCancelling }">
          {{ isCancelling ? '松开取消' : '上滑取消' }}
        </div>
      </div>
    </div>

    <!-- 定位弹窗 -->
    <van-popup v-model:show="showLocationForm" position="bottom" round style="padding: 20px;">
      <h3 style="margin: 0 0 16px;">发送位置</h3>
      <div v-if="locationLoading" style="text-align:center; padding: 20px 0;">
        <van-loading size="24" />  
        <p style="margin-top: 8px; color: #999; font-size: 13px;">正在获取位置...</p>
      </div>
      <div v-else-if="locationError" style="text-align:center; padding: 12px 0;">
        <p style="color: #ee0a24; font-size: 13px; margin-bottom: 12px;">{{ locationError }}</p>
        <van-button size="small" @click="fetchGpsLocation">重新获取</van-button>
      </div>
      <template v-else>
        <van-field v-model="locationForm.poiName" label="地点名" placeholder="地点名称（选填）" />
        <van-field v-model="locationForm.address" label="地址" placeholder="地址描述（选填）" />
        <van-cell title="纬度" :value="locationForm.latitude" />
        <van-cell title="经度" :value="locationForm.longitude" />
      </template>
      <div style="padding-top: 16px; display: flex; gap: 12px;">
        <van-button block @click="showLocationForm = false">取消</van-button>
        <van-button type="primary" block @click="handleSendLocation" :disabled="locationLoading || !!locationError">发送</van-button>
      </div>
    </van-popup>

    <!-- 分享弹窗 -->
    <van-popup v-model:show="showShareForm" position="bottom" round style="padding: 20px;">
      <h3 style="margin: 0 0 16px;">发送分享</h3>
      <van-field v-model="shareForm.shareTitle" label="标题" placeholder="分享标题" />
      <van-field v-model="shareForm.shareDesc" label="描述" placeholder="分享描述（选填）" />
      <van-field v-model="shareForm.shareUrl" label="链接" placeholder="https://..." />
      <div style="padding-top: 16px;">
        <van-button type="primary" block @click="handleSendShare">发送</van-button>
      </div>
    </van-popup>

    <!-- 群成员面板 -->
    <van-popup v-model:show="showMembers" position="right" style="width: 75%; height: 100%; padding: 16px; overflow-y: auto;">
      <!-- 群资料区域 -->
      <div class="group-info-section">
        <div class="group-info-row">
          <span class="group-info-label">群名称</span>
          <span v-if="!editingGroupInfo" class="group-info-value">{{ groupInfo.name || '未命名群聊' }}</span>
          <van-field v-else v-model="editForm.name" placeholder="输入群名称" size="small" style="flex:1; padding:0;" />
        </div>
        <div class="group-info-row">
          <span class="group-info-label">群公告</span>
          <span v-if="!editingGroupInfo" class="group-info-value">{{ groupInfo.announcement || '暂无公告' }}</span>
          <van-field v-else v-model="editForm.announcement" placeholder="输入群公告" size="small" type="textarea" rows="2" autosize style="flex:1; padding:0;" />
        </div>
        <div v-if="isGroupOwner" style="text-align:right; margin-top: 8px;">
          <van-button v-if="!editingGroupInfo" size="mini" plain type="primary" @click="startEditGroup">修改资料</van-button>
          <template v-else>
            <van-button size="mini" @click="editingGroupInfo = false" style="margin-right: 8px;">取消</van-button>
            <van-button size="mini" type="primary" @click="saveGroupInfo">保存</van-button>
          </template>
        </div>
      </div>

      <h3 style="margin: 12px 0 12px; display: flex; align-items: center; justify-content: space-between;">
        <span>群成员 ({{ memberList.length }})</span>
        <span style="display: flex; gap: 12px;">
          <van-icon name="plus" size="20" color="#1989fa" @click="showInvitePopup = true" />
          <van-icon v-if="isGroupOwner" name="minus" size="20" color="#ee0a24" @click="showKickMode = !showKickMode" />
        </span>
      </h3>
      <div class="member-grid" ref="memberGridRef" @scroll="onMemberScroll">
        <div v-for="m in visibleMembers" :key="m.userId" class="member-item" :class="{ 'kick-mode': showKickMode && m.userId !== userStore.userId }">
          <div style="position:relative;">
            <van-image round width="44" height="44" :src="m.avatar">
              <template #error><van-icon name="user-o" size="22" /></template>
            </van-image>
            <van-icon v-if="showKickMode && m.userId !== userStore.userId" name="cross" size="14" class="kick-badge" @click="kickMember(m)" />
            <van-icon v-if="mutedUserIds.has(m.userId)" name="volume-o" size="12" class="mute-badge" />
          </div>
          <span class="member-name">{{ truncName(m.nickname || m.userId) }}</span>
        </div>
      </div>

      <!-- 群主管理按钮 -->
      <div v-if="isGroupOwner" class="owner-actions">
        <van-button size="small" type="danger" plain @click="showDismissConfirm = true">解散群</van-button>
        <van-button size="small" type="warning" plain @click="showMuteMode = true">禁言</van-button>
        <van-button size="small" plain @click="openUnmutePopup">取消禁言</van-button>
      </div>
    </van-popup>

    <!-- 解散群确认弹窗 -->
    <van-dialog v-model:show="showDismissConfirm" title="解散群聊" message="解散后所有成员将被移除，群聊消息将无法恢复。确认解散？" show-cancel-button @confirm="handleDismiss" />

    <!-- 禁言选择成员弹窗 -->
    <van-popup v-model:show="showMuteMode" position="bottom" round style="height: 50%; padding: 16px; overflow-y: auto;">
      <h3 style="margin: 0 0 12px;">选择要禁言的成员</h3>
      <van-checkbox-group v-model="muteSelected">
        <van-cell-group>
          <van-cell v-for="m in muteableMembers" :key="m.userId" :title="m.nickname || m.userId" clickable @click="toggleMuteSelect(m.userId)">
            <template #right-icon>
              <van-checkbox :name="m.userId" shape="square" />
            </template>
          </van-cell>
        </van-cell-group>
      </van-checkbox-group>
      <div style="padding: 16px 0;">
        <van-button type="warning" block :disabled="muteSelected.length === 0" @click="confirmMute">确认禁言</van-button>
      </div>
    </van-popup>

    <!-- 取消禁言弹窗 -->
    <van-popup v-model:show="showUnmutePopup" position="bottom" round style="height: 50%; padding: 16px; overflow-y: auto;">
      <h3 style="margin: 0 0 12px;">选择要取消禁言的成员</h3>
      <div v-if="mutedMemberList.length === 0" style="text-align:center; padding: 30px 0; color: #999;">暂无被禁言成员</div>
      <van-checkbox-group v-model="unmuteSelected" v-else>
        <van-cell-group>
          <van-cell v-for="m in mutedMemberList" :key="m.userId" :title="m.nickname || m.userId" clickable @click="toggleUnmuteSelect(m.userId)">
            <template #right-icon>
              <van-checkbox :name="m.userId" shape="square" />
            </template>
          </van-cell>
        </van-cell-group>
      </van-checkbox-group>
      <div style="padding: 16px 0;">
        <van-button type="primary" block :disabled="unmuteSelected.length === 0" @click="confirmUnmute">取消禁言</van-button>
      </div>
    </van-popup>

    <!-- 邀请好友入群弹窗 -->
    <van-popup v-model:show="showInvitePopup" position="bottom" round style="height: 60%; padding: 16px; overflow-y: auto;">
      <h3 style="margin: 0 0 12px;">选择好友加入群聊</h3>
      <div v-if="inviteFriends.length === 0" style="text-align:center; padding: 30px 0; color: #999;">没有可邀请的好友</div>
      <van-checkbox-group v-model="inviteSelected" v-else>
        <van-cell-group>
          <van-cell v-for="f in inviteFriends" :key="f.friendId" :title="f.remark || f.nickname || f.friendId" clickable @click="toggleInvite(f.friendId)">
            <template #right-icon>
              <van-checkbox :name="f.friendId" shape="square" />
            </template>
          </van-cell>
        </van-cell-group>
      </van-checkbox-group>
      <div style="padding: 16px 0;">
        <van-button type="primary" block :disabled="inviteSelected.length === 0" @click="confirmInvite">确认邀请 ({{ inviteSelected.length }})</van-button>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import axios from 'axios'
import { useUserStore } from '@/stores/user'
import { useChatStore } from '@/stores/chat'
import { useWebSocketStore } from '@/stores/websocket'
import { sendMessage, getMessages, revokeMessage } from '@/api/chat'
import { sendGroupMessage, getGroupHistory, getGroupDetail, getGroupMembers, revokeGroupMessage, addGroupMembers, removeGroupMembers, updateGroup, dismissGroup, muteMembers, unmuteMembers, getMutedMembers } from '@/api/group'
import { getProfile } from '@/api/profile'
import { getFriendList } from '@/api/relation'
import MessageItem from '@/components/MessageItem.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()
const wsStore = useWebSocketStore()

const chatType = computed(() => route.params.type)
const targetId = computed(() => route.params.targetId)
const chatKey = computed(() => `${chatType.value}_${targetId.value}`)

const chatTitle = ref('')
const messages = ref([])
const inputText = ref('')
const showActions = ref(false)
const messageListRef = ref(null)
const loadingMore = ref(false)
const noMore = ref(false)
const PAGE_SIZE = 15
const MAX_VISIBLE = 30 // 最多保留的消息数，超过则裁剪

// 对方头像（单聊）
const oppositeAvatar = ref('')
const avatarMap = ref({}) // 群聊成员头像缓存 userId -> avatarUrl

// 文件上传相关
const imageInputRef = ref(null)
const videoInputRef = ref(null)
const videoUploading = ref(false)

// 录音相关
const isRecording = ref(false)
const isCancelling = ref(false)
const recordingSeconds = ref(0)
const recordingTimer = ref(null)
const audioChunks = ref([])
const mediaRecorder = ref(null)
const touchStartY = ref(0)

// 原生DOM提示（避免Vant showToast文字不显示问题）
function showTip(text, duration = 1500) {
  const el = document.createElement('div')
  el.textContent = text
  Object.assign(el.style, {
    position: 'fixed',
    top: '50%',
    left: '50%',
    transform: 'translate(-50%, -50%)',
    background: 'rgba(0,0,0,0.7)',
    color: '#fff',
    padding: '8px 16px',
    borderRadius: '6px',
    fontSize: '14px',
    zIndex: '9999',
    pointerEvents: 'none'
  })
  document.body.appendChild(el)
  setTimeout(() => el.remove(), duration)
}

// 定位弹窗
const showLocationForm = ref(false)
const locationLoading = ref(false)
const locationError = ref('')
const locationForm = ref({ poiName: '', address: '', latitude: '', longitude: '' })

// 获取GPS位置
async function fetchGpsLocation() {
  if (!navigator.geolocation) {
    locationError.value = '当前浏览器不支持定位'
    return
  }
  locationLoading.value = true
  locationError.value = ''
  navigator.geolocation.getCurrentPosition(
    (position) => {
      locationForm.value.latitude = position.coords.latitude.toFixed(6)
      locationForm.value.longitude = position.coords.longitude.toFixed(6)
      locationLoading.value = false
    },
    (err) => {
      const msgMap = {
        1: '定位权限被拒绝，请在浏览器设置中允许访问位置',
        2: '无法获取位置信息，请检查设备GPS',
        3: '获取位置超时，请重试'
      }
      locationError.value = msgMap[err.code] || '获取位置失败'
      locationLoading.value = false
    },
    { timeout: 10000, enableHighAccuracy: true }
  )
}

// 打开定位弹窗并自动获取GPS
function openLocationForm() {
  locationForm.value = { poiName: '', address: '', latitude: '', longitude: '' }
  locationError.value = ''
  showLocationForm.value = true
  fetchGpsLocation()
}

// 分享弹窗
const showShareForm = ref(false)
const shareForm = ref({ shareTitle: '', shareDesc: '', shareUrl: '' })

// 群成员面板
const showMembers = ref(false)
const memberList = ref([])
const isGroupOwner = ref(false)
const showKickMode = ref(false)
const memberGridRef = ref(null)
const memberPageSize = 20
const memberVisibleCount = ref(20)

const visibleMembers = computed(() => memberList.value.slice(0, memberVisibleCount.value))

function onMemberScroll() {
  const el = memberGridRef.value
  if (!el) return
  if (el.scrollTop + el.clientHeight >= el.scrollHeight - 10) {
    if (memberVisibleCount.value < memberList.value.length) {
      memberVisibleCount.value += memberPageSize
    }
  }
}

function truncName(name) {
  if (!name) return ''
  return name.length > 5 ? name.slice(0, 5) + '...' : name
}

// 群资料
const groupInfo = ref({ name: '', announcement: '' })
const editingGroupInfo = ref(false)
const editForm = ref({ name: '', announcement: '' })

// 群主管理：解散/禁言/取消禁言
const showDismissConfirm = ref(false)
const showMuteMode = ref(false)
const muteSelected = ref([])
const showUnmutePopup = ref(false)
const mutedMemberList = ref([])
const unmuteSelected = ref([])
const mutedUserIds = ref(new Set())

// 邀请好友入群
const showInvitePopup = ref(false)
const inviteFriends = ref([])
const inviteSelected = ref([])

// 加载聊天标题
async function loadTitle() {
  if (chatType.value === 'private') {
    try {
      const res = await getProfile(targetId.value)
      chatTitle.value = res.data.nickname || targetId.value
      oppositeAvatar.value = res.data.avatar || ''
    } catch {
      chatTitle.value = targetId.value
    }
  } else {
    try {
      const res = await getGroupDetail(targetId.value)
      chatTitle.value = res.data.name || targetId.value
    } catch {
      chatTitle.value = targetId.value
    }
  }
}

// 加载历史消息
async function loadMessages(lastMsgId = null) {
  if (loadingMore.value) return
  loadingMore.value = true
  try {
    let res
    if (chatType.value === 'private') {
      res = await getMessages({ userId: userStore.userId, oppositeId: targetId.value, lastMsgId, limit: PAGE_SIZE })
    } else {
      res = await getGroupHistory(targetId.value, { lastMsgId, limit: PAGE_SIZE })
    }
    const list = res.data || []
    if (list.length < PAGE_SIZE) noMore.value = true

    // 群聊时批量加载发送者头像
    if (chatType.value === 'group' && list.length > 0) {
      const unknownIds = [...new Set(list.map(m => m.fromId))]
        .filter(id => id !== userStore.userId && !avatarMap.value[id])
      if (unknownIds.length > 0) {
        await Promise.all(unknownIds.map(async (uid) => {
          try {
            const p = await getProfile(uid)
            if (p.data && p.data.avatar) {
              avatarMap.value[uid] = p.data.avatar
            }
          } catch {}
        }))
      }
    }

    // 历史消息是降序的，反转为正序
    const reversed = [...list].reverse()
    if (lastMsgId) {
      // 加载更多时记录当前滚动高度，插入后保持位置
      const listEl = messageListRef.value
      const prevScrollHeight = listEl ? listEl.scrollHeight : 0
      messages.value = [...reversed, ...messages.value]
      // 裁剪底部多余消息（降低 DOM 负载）
      if (messages.value.length > MAX_VISIBLE) {
        messages.value = messages.value.slice(0, MAX_VISIBLE)
      }
      await nextTick()
      if (listEl) {
        listEl.scrollTop = listEl.scrollHeight - prevScrollHeight
      }
    } else {
      messages.value = reversed
      await nextTick()
      scrollToBottom()
    }
  } catch (e) {
    console.error('[ChatView] loadMessages error:', e)
  } finally {
    loadingMore.value = false
  }
}

// 统一发送方法
async function doSend(content, msgType = 1, extraData = null) {
  try {
    const extra = extraData ? JSON.stringify(extraData) : undefined
    let res
    if (chatType.value === 'private') {
      res = await sendMessage({ fromId: userStore.userId, toId: targetId.value, content, msgType, extra })
    } else {
      res = await sendGroupMessage({ groupId: targetId.value, fromId: userStore.userId, content, msgType, extra })
    }
    messages.value.push(res.data)
    // 裁剪顶部旧消息
    if (messages.value.length > MAX_VISIBLE) {
      messages.value = messages.value.slice(-MAX_VISIBLE)
      noMore.value = false
    }
    await nextTick()
    scrollToBottom()
  } catch {}
}

// 发送文字消息
async function handleSend() {
  const text = inputText.value.trim()
  if (!text) return
  inputText.value = ''
  await doSend(text, 1)
}

// 图片上传
function triggerImageUpload() { imageInputRef.value.click() }

async function onImageSelected(e) {
  const file = e.target.files[0]
  if (!file) return
  e.target.value = ''
  const formData = new FormData()
  formData.append('file', file)
  try {
    const res = await axios.post('/api/file/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (res.data.code === 0) {
      const url = res.data.data.url
      await doSend('[图片]', 2, { imageUrl: url, fileSize: file.size })
    }
  } catch (e) { showToast('上传失败') }
}

// 视频上传
function triggerVideoUpload() { videoInputRef.value.click() }

async function onVideoSelected(e) {
  const file = e.target.files[0]
  if (!file) return
  e.target.value = ''
  // 先发一条“上传中”的临时消息
  const tempId = 'video_uploading_' + Date.now()
  const tempMsg = {
    msgId: tempId,
    fromId: userStore.userId,
    content: '',
    msgType: 8,
    extra: JSON.stringify({ uploading: true, fileName: file.name }),
    sendTime: new Date().toISOString(),
    status: 0
  }
  messages.value.push(tempMsg)
  await nextTick()
  scrollToBottom()

  const formData = new FormData()
  formData.append('file', file)
  try {
    const res = await axios.post('/api/file/upload/video', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (res.data.code === 0) {
      const url = res.data.data.url
      // 移除临时消息
      const idx = messages.value.findIndex(m => m.msgId === tempId)
      if (idx >= 0) messages.value.splice(idx, 1)
      // 发送真实视频消息
      await doSend('[视频]', 8, { videoUrl: url, fileName: file.name, fileSize: file.size })
    } else {
      const idx = messages.value.findIndex(m => m.msgId === tempId)
      if (idx >= 0) messages.value.splice(idx, 1)
      showToast('上传失败')
    }
  } catch (err) {
    const idx = messages.value.findIndex(m => m.msgId === tempId)
    if (idx >= 0) messages.value.splice(idx, 1)
    showToast('视频上传失败')
  }
}

// ===== 录音功能 =====
const recordPending = ref(false) // 正在等待麦克风授权
const isButtonPressed = ref(false) // 按钮是否处于按下状态

async function startRecording() {
  recordPending.value = true
  const startTime = Date.now()
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
    const elapsed = Date.now() - startTime
    // 如果耗时超过500ms，说明弹出了权限对话框，用户已不在按住状态
    if (elapsed > 500) {
      recordPending.value = false
      isButtonPressed.value = false
      stream.getTracks().forEach(t => t.stop())
      showTip('麦克风权限已开启，请重新按住录音')
      return
    }
    // 如果在等待期间用户已松手，直接取消
    if (!recordPending.value || !isButtonPressed.value) {
      recordPending.value = false
      stream.getTracks().forEach(t => t.stop())
      showTip('语音时间太短')
      return
    }
    recordPending.value = false
    audioChunks.value = []
    mediaRecorder.value = new MediaRecorder(stream)
    mediaRecorder.value.ondataavailable = (e) => {
      if (e.data.size > 0) audioChunks.value.push(e.data)
    }
    mediaRecorder.value.start()
    isRecording.value = true
    isCancelling.value = false
    recordingSeconds.value = 0
    recordingTimer.value = setInterval(() => {
      recordingSeconds.value++
      if (recordingSeconds.value >= 60) stopAndSend()
    }, 1000)
  } catch (e) {
    recordPending.value = false
    isButtonPressed.value = false
    showTip('麦克风权限被拒绝')
  }
}

async function stopAndSend() {
  // 如果还在等待麦克风授权，标记取消
  if (recordPending.value) {
    recordPending.value = false
    return
  }
  if (!isRecording.value) return
  clearInterval(recordingTimer.value)
  isRecording.value = false
  const seconds = recordingSeconds.value
  // 停止所有轨道
  mediaRecorder.value.stream.getTracks().forEach(t => t.stop())

  if (isCancelling.value) {
    isCancelling.value = false
    mediaRecorder.value.stop()
    return
  }
  if (seconds < 1) {
    mediaRecorder.value.stop()
    showTip('录音时间太短')
    return
  }

  mediaRecorder.value.onstop = async () => {
    const mimeType = mediaRecorder.value.mimeType || 'audio/webm'
    const blob = new Blob(audioChunks.value, { type: mimeType })
    const ext = mimeType.includes('ogg') ? 'ogg' : 'webm'
    const file = new File([blob], `voice_${Date.now()}.${ext}`, { type: mimeType })
    const formData = new FormData()
    formData.append('file', file)
    try {
      const res = await axios.post('/api/file/upload/audio', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      if (res.data.code === 0) {
        const url = res.data.data.url
        await doSend('[语音]', 4, { audioUrl: url, duration: seconds })
      }
    } catch (e) { showTip('上传失败') }
  }
  mediaRecorder.value.stop()
}

function cancelRecording() {
  if (recordingTimer.value) clearInterval(recordingTimer.value)
  isRecording.value = false
  isCancelling.value = false
  if (mediaRecorder.value && mediaRecorder.value.state !== 'inactive') {
    mediaRecorder.value.stream.getTracks().forEach(t => t.stop())
    mediaRecorder.value.stop()
  }
}

// 触摸事件处理
function onRecordTouchStart(e) {
  touchStartY.value = e.touches[0].clientY
  isButtonPressed.value = true
  startRecording()
}

function onRecordTouchMove(e) {
  if (!isRecording.value) return
  const currentY = e.touches[0].clientY
  isCancelling.value = (touchStartY.value - currentY) > 60
}

function onRecordTouchEnd() {
  isButtonPressed.value = false
  stopAndSend()
}

// 鼠标事件处理（桌面端调试）
function onRecordMouseDown() {
  isButtonPressed.value = true
  startRecording()
}

function onRecordMouseUp() {
  isButtonPressed.value = false
  stopAndSend()
}

// 发送定位
async function handleSendLocation() {
  if (!locationForm.value.latitude || !locationForm.value.longitude) return showToast('未能获取位置坐标')
  await doSend('[位置]', 6, {
    poiName: locationForm.value.poiName,
    address: locationForm.value.address,
    latitude: parseFloat(locationForm.value.latitude),
    longitude: parseFloat(locationForm.value.longitude)
  })
  showLocationForm.value = false
  locationForm.value = { poiName: '', address: '', latitude: '', longitude: '' }
  locationError.value = ''
}

// 发送分享
async function handleSendShare() {
  if (!shareForm.value.shareTitle || !shareForm.value.shareUrl) return showToast('请填写标题和链接')
  await doSend(shareForm.value.shareTitle, 7, {
    shareTitle: shareForm.value.shareTitle,
    shareDesc: shareForm.value.shareDesc,
    shareUrl: shareForm.value.shareUrl
  })
  showShareForm.value = false
  shareForm.value = { shareTitle: '', shareDesc: '', shareUrl: '' }
}

// 群成员面板：首次打开时加载成员
watch(showMembers, async (val) => {
  if (val && memberList.value.length === 0) {
    try {
      // 加载群详情判断群主
      const detail = await getGroupDetail(targetId.value)
      isGroupOwner.value = detail.data.ownerId === userStore.userId
      groupInfo.value = { name: detail.data.name || '', announcement: detail.data.announcement || '' }

      const res = await getGroupMembers(targetId.value)
      const members = res.data || []
      memberList.value = members.map(m => ({
        ...m,
        avatar: m.avatar || '',
        nickname: m.nickname || m.userId
      }))

      // 加载禁言成员列表
      try {
        const mutedRes = await getMutedMembers(targetId.value)
        const mutedIds = (mutedRes.data || []).map(m => m.userId)
        mutedUserIds.value = new Set(mutedIds)
      } catch { mutedUserIds.value = new Set() }
    } catch {}
  }
  if (!val) {
    showKickMode.value = false
    memberVisibleCount.value = memberPageSize
  }
})

// 打开邀请弹窗时加载好友列表（过滤已在群内的）
watch(showInvitePopup, async (val) => {
  if (val) {
    inviteSelected.value = []
    try {
      const res = await getFriendList(userStore.userId)
      const friends = res.data || []
      const memberIds = memberList.value.map(m => m.userId)
      inviteFriends.value = friends.filter(f => !memberIds.includes(f.friendId))
    } catch {}
  }
})

function toggleInvite(friendId) {
  const idx = inviteSelected.value.indexOf(friendId)
  if (idx >= 0) {
    inviteSelected.value.splice(idx, 1)
  } else {
    inviteSelected.value.push(friendId)
  }
}

async function confirmInvite() {
  if (inviteSelected.value.length === 0) return
  try {
    await addGroupMembers({ groupId: targetId.value, memberList: inviteSelected.value })
    showInvitePopup.value = false
    // 刷新成员列表
    memberList.value = []
    showMembers.value = false
    await nextTick()
    showMembers.value = true
  } catch {}
}

async function kickMember(m) {
  if (m.userId === userStore.userId) return
  try {
    await removeGroupMembers(targetId.value, [m.userId])
    memberList.value = memberList.value.filter(item => item.userId !== m.userId)
  } catch {}
}

function startEditGroup() {
  editForm.value = { name: groupInfo.value.name, announcement: groupInfo.value.announcement }
  editingGroupInfo.value = true
}

async function saveGroupInfo() {
  try {
    const params = {}
    if (editForm.value.name !== groupInfo.value.name) params.name = editForm.value.name
    if (editForm.value.announcement !== groupInfo.value.announcement) params.announcement = editForm.value.announcement
    if (Object.keys(params).length === 0) {
      editingGroupInfo.value = false
      return
    }
    await updateGroup(targetId.value, params)
    groupInfo.value = { ...editForm.value }
    editingGroupInfo.value = false
    // 同步更新聊天标题
    if (params.name) chatTitle.value = params.name
  } catch {}
}

// 解散群
async function handleDismiss() {
  try {
    await dismissGroup(targetId.value, userStore.userId)
    router.replace('/conversations')
  } catch {}
}

// 禁言相关
const muteableMembers = computed(() => memberList.value.filter(m => m.userId !== userStore.userId))

function toggleMuteSelect(userId) {
  const idx = muteSelected.value.indexOf(userId)
  if (idx >= 0) muteSelected.value.splice(idx, 1)
  else muteSelected.value.push(userId)
}

async function confirmMute() {
  if (muteSelected.value.length === 0) return
  try {
    await muteMembers(targetId.value, muteSelected.value, 1440) // 默认禁言24小时
    muteSelected.value.forEach(id => mutedUserIds.value.add(id))
    muteSelected.value = []
    showMuteMode.value = false
  } catch {}
}

// 取消禁言相关
async function openUnmutePopup() {
  try {
    const res = await getMutedMembers(targetId.value)
    mutedMemberList.value = res.data || []
  } catch { mutedMemberList.value = [] }
  unmuteSelected.value = []
  showUnmutePopup.value = true
}

function toggleUnmuteSelect(userId) {
  const idx = unmuteSelected.value.indexOf(userId)
  if (idx >= 0) unmuteSelected.value.splice(idx, 1)
  else unmuteSelected.value.push(userId)
}

async function confirmUnmute() {
  if (unmuteSelected.value.length === 0) return
  try {
    await unmuteMembers(targetId.value, unmuteSelected.value)
    unmuteSelected.value.forEach(id => mutedUserIds.value.delete(id))
    unmuteSelected.value = []
    showUnmutePopup.value = false
  } catch {}
}

// 撤回消息
async function handleRevokeMsg(msgId) {
  try {
    if (chatType.value === 'private') {
      await revokeMessage(userStore.userId, msgId)
    } else {
      await revokeGroupMessage(userStore.userId, msgId)
    }
    // 本地更新消息状态
    const idx = messages.value.findIndex(m => m.msgId === msgId)
    if (idx >= 0) {
      messages.value[idx] = { ...messages.value[idx], status: 1 }
    }
  } catch (e) {
    console.error('撤回失败', e)
  }
}

// WebSocket消息处理
function handleChatMsg(msg) {
  if (chatType.value === 'private' && msg.fromId === targetId.value) {
    messages.value.push(msg)
    // 裁剪顶部旧消息
    if (messages.value.length > MAX_VISIBLE) {
      messages.value = messages.value.slice(-MAX_VISIBLE)
      noMore.value = false
    }
    nextTick(() => scrollToBottom())
  }
}

function handleGroupMsg(msg) {
  if (chatType.value === 'group' && String(msg.groupId) === String(targetId.value) && msg.fromId !== userStore.userId) {
    messages.value.push(msg)
    // 裁剪顶部旧消息
    if (messages.value.length > MAX_VISIBLE) {
      messages.value = messages.value.slice(-MAX_VISIBLE)
      noMore.value = false
    }
    nextTick(() => scrollToBottom())
    // 加载发送者头像（如果还没缓存）
    if (!avatarMap.value[msg.fromId]) {
      getProfile(msg.fromId).then(p => {
        if (p.data && p.data.avatar) avatarMap.value[msg.fromId] = p.data.avatar
      }).catch(() => {})
    }
  }
}

function handleRevoke(msg) {
  const idx = messages.value.findIndex(m => m.msgId === msg.msgId)
  if (idx >= 0) messages.value[idx] = { ...messages.value[idx], status: 1 }
}

function scrollToBottom() {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

// 滚动到顶部时加载更多
function handleScroll() {
  if (
    messageListRef.value &&
    messageListRef.value.scrollTop === 0 &&
    !loadingMore.value &&
    !noMore.value &&
    messages.value.length > 0
  ) {
    const oldestMsgId = messages.value[0].msgId
    loadMessages(oldestMsgId)
  }
}

onMounted(() => {
  // 标记当前聊天，新消息不计入未读
  chatStore.setCurrentChat(chatKey.value)
  // 清除该会话的未读
  const contactType = chatType.value === 'private' ? 1 : 2
  chatStore.clearUnread(targetId.value, contactType)
  loadTitle()
  loadMessages()
  wsStore.onMessage('chat', handleChatMsg)
  wsStore.onMessage('group_chat', handleGroupMsg)
  wsStore.onMessage('revoke', handleRevoke)
  wsStore.onMessage('group_revoke', handleRevoke)
})

onUnmounted(() => {
  chatStore.setCurrentChat('')
  wsStore.offMessage('chat', handleChatMsg)
  wsStore.offMessage('group_chat', handleGroupMsg)
  wsStore.offMessage('revoke', handleRevoke)
  wsStore.offMessage('group_revoke', handleRevoke)
  // 清理录音状态
  cancelRecording()
})
</script>

<style scoped lang="scss">
.chat-page {
  height: 100vh;
  display: flex;
  flex-direction: column;

  .message-list {
    flex: 1;
    overflow-y: auto;
    padding: 10px 0;
    background: #f7f8fa;

    .loading-more {
      text-align: center;
      padding: 10px;
    }
  }

  .chat-input {
    border-top: 1px solid #eee;
    background: #fff;
    padding: 8px;

    .toggle-actions-btn {
      color: #1989fa;
      cursor: pointer;
      margin-top: 4px;
    }

    .action-panel {
      padding: 12px 8px;
      background: #f7f8fa;
      border-radius: 8px;
      margin-top: 8px;

      .action-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 12px;
        margin-bottom: 12px;

        .action-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 6px;
          cursor: pointer;

          .action-icon-wrapper {
            width: 48px;
            height: 48px;
            border-radius: 12px;
            background: #fff;
            display: flex;
            align-items: center;
            justify-content: center;
            box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
            transition: background 0.2s;
            .van-icon { color: #1989fa; }
          }

          &:active .action-icon-wrapper {
            background: #e8f4ff;
          }

          span {
            font-size: 11px;
            color: #666;
          }
        }
      }

      .hold-talk-btn {
        width: 100%;
        height: 40px;
        line-height: 40px;
        border: none;
        border-radius: 20px;
        background: linear-gradient(135deg, #1989fa, #47b2ff);
        color: #fff;
        font-size: 14px;
        font-weight: 500;
        cursor: pointer;
        user-select: none;
        -webkit-user-select: none;
        touch-action: none;
        letter-spacing: 2px;
        box-shadow: 0 2px 8px rgba(25, 137, 250, 0.3);
        transition: transform 0.1s;

        &:active {
          transform: scale(0.96);
          background: linear-gradient(135deg, #1472d4, #3a9ee6);
        }
      }
    }
  }
}

// 录音遮罩层
.recording-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;

  .recording-content {
    background: rgba(0, 0, 0, 0.75);
    border-radius: 12px;
    padding: 24px 32px;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;

    .recording-icon {
      font-size: 48px;
      color: #fff;
      animation: mic-pulse 1.2s ease-in-out infinite;

      &.cancel {
        color: #ee0a24;
        animation: none;
      }
    }

    .recording-time {
      color: #fff;
      font-size: 20px;
      font-weight: 500;
    }

    .recording-hint {
      color: rgba(255, 255, 255, 0.7);
      font-size: 13px;

      &.cancel {
        color: #ee0a24;
        font-weight: 500;
      }
    }
  }
}

@keyframes mic-pulse {
  0%, 100% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.15); opacity: 0.8; }
}
.member-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  max-height: 360px;
  overflow-y: auto;
}

.member-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  .member-name {
    font-size: 11px;
    color: #666;
    text-align: center;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    width: 100%;
  }
}

.kick-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background: #ee0a24;
  color: #fff;
  border-radius: 50%;
  width: 18px;
  height: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.mute-badge {
  position: absolute;
  bottom: -2px;
  right: -2px;
  background: #ff976a;
  color: #fff;
  border-radius: 50%;
  width: 16px;
  height: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.owner-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid #eee;
}

.group-info-section {
  background: #f7f8fa;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 4px;
  .group-info-row {
    display: flex;
    align-items: flex-start;
    margin-bottom: 8px;
    &:last-child { margin-bottom: 0; }
  }
  .group-info-label {
    font-size: 13px;
    color: #999;
    width: 52px;
    flex-shrink: 0;
    line-height: 24px;
  }
  .group-info-value {
    font-size: 14px;
    color: #333;
    line-height: 24px;
    word-break: break-all;
  }
}
</style>
