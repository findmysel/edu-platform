<template>
  <div class="my-courses">
    <div class="page-header">
      <h2>我的课程</h2>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="观看历史" name="history">
        <div v-loading="loading">
          <div v-if="history.length" class="room-grid">
            <LiveRoomCard v-for="room in history" :key="room.id" :room="room"
              @click="router.push(`/live/${room.id}`)" />
          </div>
          <el-empty v-else description="暂无观看记录" />
        </div>
      </el-tab-pane>
      <el-tab-pane label="学习报告" name="report">
        <el-row :gutter="20">
          <el-col :span="8" v-for="item in reportCards" :key="item.label">
            <el-card class="report-card">
              <div class="report-value">{{ item.value }}</div>
              <div class="report-label">{{ item.label }}</div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { analyticsApi } from '@/api/analytics'
import { liveApi } from '@/api/live'
import LiveRoomCard from '@/components/LiveRoomCard.vue'

const router = useRouter()
const activeTab = ref('history')
const loading = ref(false)
const history = ref([])
const report = ref({})

const reportCards = computed(() => [
  {
    label: '观看课程数',
    value: report.value.totalLiveRooms || 0
  },
  {
    label: '累计学习时长',
    value: formatDuration(report.value.totalWatchDuration)
  },
  {
    label: '获得资源数',
    value: 0
  }
])

const formatDuration = (seconds) => {
  if (!seconds) return '0分钟'
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  return h > 0 ? `${h}小时${m}分钟` : `${m}分钟`
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await liveApi.getRoomList({ pageNum: 1, pageSize: 12, status: 2 })
    history.value = res?.records || []
    report.value = await analyticsApi.getStudentReport() || {}
  } catch {
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.page-header { margin-bottom: 20px; }
.page-header h2 { font-size: 22px; font-weight: 700; }
.room-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 20px; margin-top: 16px; }
.report-card :deep(.el-card__body) { text-align: center; padding: 32px; }
.report-value { font-size: 32px; font-weight: 700; color: #409EFF; }
.report-label { font-size: 14px; color: #909399; margin-top: 8px; }
</style>
