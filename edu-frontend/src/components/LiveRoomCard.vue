<template>
  <div class="room-card" @click="$emit('click')">
    <div class="room-cover">
      <img :src="room.coverUrl || defaultCover" :alt="room.title" />
      <div class="room-status" :class="statusClass">{{ statusLabel }}</div>
      <div v-if="room.status === 1" class="viewer-count">
        <el-icon><View /></el-icon> {{ room.viewerCount || 0 }}人在线
      </div>
    </div>
    <div class="room-info">
      <h4 class="room-title">{{ room.title }}</h4>
      <div class="room-teacher">
        <el-icon><UserFilled /></el-icon> {{ room.teacherName }}
      </div>
      <div class="room-time">{{ formatTime(room.scheduledTime || room.startTime) }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import dayjs from 'dayjs'

const props = defineProps({ room: Object })
defineEmits(['click'])

const defaultCover = 'https://via.placeholder.com/320x180?text=Live'

const statusClass = computed(() => ({
  'status-live': props.room.status === 1,
  'status-upcoming': props.room.status === 0,
  'status-ended': props.room.status === 2
}))

const statusLabel = computed(() => ({ 0: '未开始', 1: '直播中', 2: '已结束' }[props.room.status]))

const formatTime = (t) => t ? dayjs(t).format('MM-DD HH:mm') : ''
</script>

<style scoped>
.room-card { border-radius: 8px; overflow: hidden; background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.08); cursor: pointer; transition: transform 0.2s, box-shadow 0.2s; }
.room-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); }
.room-cover { position: relative; padding-top: 56.25%; }
.room-cover img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; }
.room-status { position: absolute; top: 8px; left: 8px; padding: 2px 8px; border-radius: 4px; font-size: 12px; font-weight: 600; color: #fff; }
.status-live { background: #f56c6c; }
.status-upcoming { background: #e6a23c; }
.status-ended { background: #909399; }
.viewer-count { position: absolute; bottom: 8px; right: 8px; background: rgba(0,0,0,0.6); color: #fff; font-size: 12px; padding: 2px 8px; border-radius: 4px; display: flex; align-items: center; gap: 4px; }
.room-info { padding: 12px; }
.room-title { font-size: 14px; font-weight: 600; margin-bottom: 8px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.room-teacher, .room-time { font-size: 12px; color: #909399; display: flex; align-items: center; gap: 4px; margin-top: 4px; }
</style>
