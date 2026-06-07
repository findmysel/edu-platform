<template>
  <div class="live-room" v-loading="loading">
    <template v-if="room">
      <div class="room-layout">
        <!-- 左侧：播放器 + 信息 -->
        <div class="player-section">
          <div class="video-wrapper">
            <video ref="videoEl" class="video-player" controls autoplay muted></video>
            <div v-if="room.status !== 1" class="video-overlay">
              <el-icon size="48" color="#fff"><VideoPlay /></el-icon>
              <p>{{ room.status === 0 ? '直播未开始' : '直播已结束' }}</p>
            </div>
          </div>
          <div class="room-meta">
            <div class="room-meta-left">
              <h2>{{ room.title }}</h2>
              <div class="room-tags">
                <el-tag :type="room.status === 1 ? 'danger' : room.status === 0 ? 'warning' : 'info'" size="small">
                  {{ { 0: '未开始', 1: '直播中', 2: '已结束' }[room.status] }}
                </el-tag>
                <span class="viewer-info">
                  <el-icon><View /></el-icon> {{ room.viewerCount || 0 }} 人在线
                </span>
              </div>
              <div class="teacher-info">
                <el-icon><UserFilled /></el-icon> {{ room.teacherName }}
              </div>
              <p class="description">{{ room.description }}</p>
            </div>
          </div>
        </div>

        <!-- 右侧：聊天区 -->
        <div class="chat-section">
          <div class="chat-header">
            <span>聊天室</span>
            <el-tag size="small" type="success">{{ onlineCount }} 人在线</el-tag>
          </div>
          <div ref="chatListEl" class="chat-list">
            <div v-for="(msg, i) in messages" :key="i" class="chat-item"
              :class="{ 'system-msg': msg.type === 3, 'self-msg': msg.userId === currentUserId }">
              <span v-if="msg.type === 3" class="system-text">{{ msg.content }}</span>
              <template v-else>
                <span class="chat-username">{{ msg.username }}:</span>
                <span class="chat-content">{{ msg.content }}</span>
              </template>
            </div>
          </div>
          <div class="chat-input">
            <el-input v-model="chatInput" placeholder="发送消息..." maxlength="200"
              @keyup.enter="sendMessage" :disabled="!wsConnected">
              <template #append>
                <el-button @click="sendMessage" :disabled="!wsConnected">发送</el-button>
              </template>
            </el-input>
          </div>
        </div>
      </div>
    </template>
    <el-empty v-else-if="!loading" description="直播间不存在" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import flvjs from 'flv.js'
import { liveApi } from '@/api/live'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(true)
const room = ref(null)
const videoEl = ref(null)
const chatListEl = ref(null)
const chatInput = ref('')
const messages = ref([])
const wsConnected = ref(false)
const onlineCount = ref(0)

const currentUserId = computed(() => userStore.userInfo?.userId)

let flvPlayer = null
let ws = null

const loadRoom = async () => {
  try {
    room.value = await liveApi.getRoomDetail(route.params.id)
  } catch {
    ElMessage.error('直播间不存在')
  } finally {
    loading.value = false
  }
}

const initPlayer = (pullUrl) => {
  if (!flvjs.isSupported()) return
  // 将绝对 FLV 地址转为 Vite 代理路径，避免浏览器 CORS 限制
  // 例如: http://localhost:8080/live/xxx.flv → /flv-proxy/live/xxx.flv
  let proxiedUrl = pullUrl
  try {
    const urlObj = new URL(pullUrl)
    proxiedUrl = `/flv-proxy${urlObj.pathname}`
  } catch {
    proxiedUrl = pullUrl
  }
  flvPlayer = flvjs.createPlayer({
    type: 'flv',
    url: proxiedUrl,
    isLive: true,
    hasAudio: true,
    hasVideo: true
  })
  flvPlayer.attachMediaElement(videoEl.value)
  flvPlayer.load()
  flvPlayer.play()
}

const connectWebSocket = () => {
  const userId = userStore.userInfo?.userId || 0
  const username = encodeURIComponent(userStore.userInfo?.nickname || '游客')
  const wsUrl = `ws://${location.host}/ws/chat/${route.params.id}/${userId}/${username}`
  ws = new WebSocket(wsUrl)

  ws.onopen = () => { wsConnected.value = true }
  ws.onclose = () => { wsConnected.value = false }
  ws.onerror = () => { wsConnected.value = false }
  ws.onmessage = (e) => {
    try {
      const msg = JSON.parse(e.data)
      messages.value.push(msg)
      // 更新在线人数（系统消息后重新计算）
      if (messages.value.length > 200) messages.value.shift()
      nextTick(() => {
        if (chatListEl.value) {
          chatListEl.value.scrollTop = chatListEl.value.scrollHeight
        }
      })
    } catch {}
  }
}

const sendMessage = () => {
  if (!chatInput.value.trim() || !ws || ws.readyState !== WebSocket.OPEN) return
  ws.send(chatInput.value.trim())
  chatInput.value = ''
}

onMounted(async () => {
  await loadRoom()
  if (room.value?.status === 1) {
    connectWebSocket()
    if (room.value.pullUrl) {
      await nextTick()
      initPlayer(room.value.pullUrl)
    }
  }
})

onUnmounted(() => {
  if (flvPlayer) { flvPlayer.destroy() }
  if (ws) { ws.close() }
})
</script>

<style scoped>
.live-room { min-height: 500px; }
.room-layout { display: grid; grid-template-columns: 1fr 340px; gap: 20px; }
.player-section { display: flex; flex-direction: column; gap: 16px; }
.video-wrapper { position: relative; background: #000; border-radius: 8px; overflow: hidden; aspect-ratio: 16/9; }
.video-player { width: 100%; height: 100%; display: block; }
.video-overlay {
  position: absolute; inset: 0; display: flex; flex-direction: column;
  align-items: center; justify-content: center; background: rgba(0,0,0,0.6); color: #fff;
}
.video-overlay p { margin-top: 12px; font-size: 16px; }
.room-meta { background: #fff; border-radius: 8px; padding: 16px; }
.room-meta h2 { font-size: 20px; font-weight: 700; margin-bottom: 10px; }
.room-tags { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.viewer-info { display: flex; align-items: center; gap: 4px; font-size: 14px; color: #606266; }
.teacher-info { display: flex; align-items: center; gap: 4px; font-size: 14px; color: #606266; margin-bottom: 8px; }
.description { font-size: 14px; color: #909399; }
.chat-section { background: #fff; border-radius: 8px; display: flex; flex-direction: column; height: calc(100vh - 160px); min-height: 480px; }
.chat-header { padding: 12px 16px; border-bottom: 1px solid #f0f0f0; display: flex; justify-content: space-between; align-items: center; font-weight: 600; }
.chat-list { flex: 1; overflow-y: auto; padding: 12px 16px; display: flex; flex-direction: column; gap: 6px; }
.chat-item { font-size: 13px; word-break: break-all; }
.system-msg .system-text { color: #909399; font-style: italic; }
.self-msg .chat-username { color: #409EFF; }
.chat-username { color: #e6a23c; font-weight: 600; margin-right: 4px; }
.chat-content { color: #303133; }
.chat-input { padding: 12px; border-top: 1px solid #f0f0f0; }

@media (max-width: 900px) {
  .room-layout { grid-template-columns: 1fr; }
  .chat-section { height: 400px; }
}
</style>
