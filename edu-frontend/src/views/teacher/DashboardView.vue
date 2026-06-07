<template>
  <div class="teacher-dashboard">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="item in stats" :key="item.label">
        <el-card class="stat-card">
          <div class="stat-icon" :style="{ background: item.color }">
            <el-icon size="28" color="#fff"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="16">
        <el-card header="我的直播间">
          <el-table :data="myRooms" style="width:100%" size="small">
            <el-table-column prop="title" label="标题" min-width="200" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'danger' : row.status === 0 ? 'warning' : 'info'" size="small">
                  {{ { 0: '未开始', 1: '直播中', 2: '已结束' }[row.status] }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="viewerCount" label="观看人数" width="100" />
            <el-table-column label="操作" width="160">
              <template #default="{ row }">
                <el-button v-if="row.status === 0" type="primary" size="small" @click="startLive(row.id)">开始直播</el-button>
                <el-button v-if="row.status === 1" type="danger" size="small" @click="stopLive(row.id)">结束直播</el-button>
                <el-button size="small" @click="router.push(`/live/${row.id}`)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="card-footer">
            <el-button type="primary" @click="router.push('/teacher/live/create')">+ 创建直播间</el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card header="快速入口">
          <div class="quick-links">
            <div class="quick-link" @click="router.push('/teacher/live/create')">
              <el-icon size="32" color="#409EFF"><Plus /></el-icon>
              <span>创建直播</span>
            </div>
            <div class="quick-link" @click="router.push('/teacher/resources')">
              <el-icon size="32" color="#67c23a"><Upload /></el-icon>
              <span>上传资源</span>
            </div>
            <div class="quick-link" @click="router.push('/teacher/analytics')">
              <el-icon size="32" color="#e6a23c"><DataLine /></el-icon>
              <span>教学数据</span>
            </div>
            <div class="quick-link" @click="router.push('/live')">
              <el-icon size="32" color="#f56c6c"><VideoPlay /></el-icon>
              <span>直播广场</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { liveApi } from '@/api/live'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const myRooms = ref([])

const stats = computed(() => [
  { label: '我的直播间', value: myRooms.value.length, icon: 'VideoCameraFilled', color: '#409EFF' },
  { label: '正在直播', value: myRooms.value.filter(r => r.status === 1).length, icon: 'Live', color: '#f56c6c' },
  { label: '历史场次', value: myRooms.value.filter(r => r.status === 2).length, icon: 'Clock', color: '#e6a23c' },
  { label: '总观看人次', value: myRooms.value.reduce((s, r) => s + (r.maxViewerCount || 0), 0), icon: 'User', color: '#67c23a' }
])

const startLive = async (id) => {
  await liveApi.startLive(id)
  ElMessage.success('直播已开始')
  loadRooms()
}

const stopLive = async (id) => {
  await liveApi.stopLive(id)
  ElMessage.success('直播已结束')
  loadRooms()
}

const loadRooms = async () => {
  const res = await liveApi.getRoomList({ pageNum: 1, pageSize: 20 })
  myRooms.value = (res?.records || []).filter(r => r.teacherId == userStore.userInfo?.userId)
}

onMounted(loadRooms)
</script>

<style scoped>
.stat-card { display: flex; align-items: center; gap: 16px; }
:deep(.el-card__body) { display: flex; align-items: center; gap: 16px; padding: 20px; }
.stat-icon { width: 56px; height: 56px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stat-value { font-size: 28px; font-weight: 700; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.card-footer { margin-top: 16px; }
.quick-links { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.quick-link { display: flex; flex-direction: column; align-items: center; gap: 8px; padding: 16px; border-radius: 8px; cursor: pointer; transition: background 0.2s; font-size: 13px; color: #606266; }
.quick-link:hover { background: #f5f7fa; }
</style>
