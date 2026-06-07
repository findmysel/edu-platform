<template>
  <div class="analytics">
    <el-row :gutter="20">
      <el-col :span="8" v-for="item in stats" :key="item.label">
        <el-card class="stat-card">
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="24">
        <el-card header="直播间数据明细">
          <el-select v-model="selectedRoomId" placeholder="选择直播间" style="width:300px;margin-bottom:16px"
            @change="loadRoomStats">
            <el-option v-for="r in myRooms" :key="r.id" :label="r.title" :value="r.id" />
          </el-select>
          <el-descriptions v-if="roomStats" :column="3" border>
            <el-descriptions-item label="总观看人数">{{ roomStats.totalViewers || 0 }}</el-descriptions-item>
            <el-descriptions-item label="平均观看时长">{{ formatDuration(roomStats.watchStats?.total_duration) }}</el-descriptions-item>
          </el-descriptions>
          <el-empty v-else-if="selectedRoomId" description="暂无数据" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { analyticsApi } from '@/api/analytics'
import { liveApi } from '@/api/live'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const myRooms = ref([])
const selectedRoomId = ref(null)
const roomStats = ref(null)
const teacherReport = ref({ totalViewers: 0 })

const stats = computed(() => [
  { label: '直播间总数', value: myRooms.value.length },
  { label: '累计观看人次', value: teacherReport.value.totalViewers || 0 },
  { label: '历史场次', value: myRooms.value.filter(r => r.status === 2).length }
])

const formatDuration = (seconds) => {
  if (!seconds) return '0分钟'
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  return h > 0 ? `${h}小时${m}分钟` : `${m}分钟`
}

const loadRoomStats = async () => {
  if (!selectedRoomId.value) return
  try {
    roomStats.value = await analyticsApi.getLiveStats(selectedRoomId.value)
  } catch { roomStats.value = null }
}

onMounted(async () => {
  const res = await liveApi.getRoomList({ pageNum: 1, pageSize: 50 })
  myRooms.value = (res?.records || []).filter(r => r.teacherId == userStore.userInfo?.userId)
  try {
    if (myRooms.value.length > 0) {
      const report = await analyticsApi.getTeacherReport({ roomId: myRooms.value[0].id })
      teacherReport.value = report || {}
    }
  } catch {}
})
</script>

<style scoped>
.stat-card :deep(.el-card__body) { text-align: center; padding: 24px; }
.stat-value { font-size: 32px; font-weight: 700; color: #409EFF; }
.stat-label { font-size: 14px; color: #909399; margin-top: 8px; }
</style>
