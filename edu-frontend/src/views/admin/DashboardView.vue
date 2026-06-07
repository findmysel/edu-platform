<template>
  <div class="admin-dashboard">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="item in statsCards" :key="item.label">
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
      <el-col :span="24">
        <el-card header="日活跃用户（近30天）">
          <div v-if="dauData.length" ref="chartEl" style="height:300px"></div>
          <el-empty v-else description="暂无数据" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <el-card header="最新直播间">
          <el-table :data="recentLive" size="small" :show-header="true">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="teacherName" label="教师" width="100" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'danger' : 'info'" size="small">
                  {{ { 0: '未开始', 1: '直播中', 2: '已结束' }[row.status] }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="快捷操作">
          <div class="quick-actions">
            <el-button type="primary" @click="router.push('/admin/users')">用户管理</el-button>
            <el-button type="warning" @click="router.push('/admin/resources')">资源审核</el-button>
            <el-button type="info" @click="router.push('/admin/live')">直播管理</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { analyticsApi } from '@/api/analytics'
import { liveApi } from '@/api/live'
import { userApi } from '@/api/user'

const router = useRouter()
const dauData = ref([])
const recentLive = ref([])
const totalUsers = ref(0)

const statsCards = computed(() => [
  { label: '注册用户', value: totalUsers.value, icon: 'User', color: '#409EFF' },
  { label: '正在直播', value: recentLive.value.filter(r => r.status === 1).length, icon: 'VideoCameraFilled', color: '#f56c6c' },
  { label: '今日活跃', value: dauData.value[0]?.dau || 0, icon: 'TrendCharts', color: '#67c23a' },
  { label: '直播总数', value: recentLive.value.length, icon: 'DataLine', color: '#e6a23c' }
])

onMounted(async () => {
  try {
    const overview = await analyticsApi.getAdminOverview()
    dauData.value = overview?.dauList || []
  } catch {}
  try {
    const liveRes = await liveApi.getRoomList({ pageNum: 1, pageSize: 10 })
    recentLive.value = liveRes?.records || []
  } catch {}
  try {
    const users = await userApi.getUserList({ pageNum: 1, pageSize: 1 })
    totalUsers.value = users?.total || 0
  } catch {}
})
</script>

<style scoped>
.stats-row { margin-bottom: 4px; }
:deep(.stat-card .el-card__body) { display: flex; align-items: center; gap: 16px; padding: 20px; }
.stat-icon { width: 56px; height: 56px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stat-value { font-size: 28px; font-weight: 700; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.quick-actions { display: flex; gap: 12px; flex-wrap: wrap; }
</style>
