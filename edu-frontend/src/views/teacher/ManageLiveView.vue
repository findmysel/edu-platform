<template>
  <div class="manage-live">
    <div class="page-header">
      <h3>直播管理</h3>
      <el-button type="primary" @click="router.push('/teacher/live/create')">+ 创建直播间</el-button>
    </div>
    <el-card>
      <el-table :data="rooms" v-loading="loading" style="width:100%">
        <el-table-column prop="title" label="直播间标题" min-width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'danger' : row.status === 0 ? 'warning' : 'info'" size="small">
              {{ { 0: '未开始', 1: '直播中', 2: '已结束' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewerCount" label="当前在线" width="100" />
        <el-table-column prop="maxViewerCount" label="最高人数" width="100" />
        <el-table-column prop="scheduledTime" label="预定时间" width="160">
          <template #default="{ row }">{{ row.scheduledTime ? dayjs(row.scheduledTime).format('MM-DD HH:mm') : '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" size="small" @click="startLive(row.id)">开始</el-button>
            <el-button v-if="row.status === 1" type="danger" size="small" @click="stopLive(row.id)">结束</el-button>
            <el-button size="small" @click="router.push(`/live/${row.id}`)">查看</el-button>
            <el-button v-if="row.status !== 1" type="danger" size="small" plain @click="deleteRoom(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { liveApi } from '@/api/live'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const rooms = ref([])

const loadRooms = async () => {
  loading.value = true
  try {
    const res = await liveApi.getRoomList({ pageNum: 1, pageSize: 50 })
    rooms.value = (res?.records || []).filter(r => r.teacherId == userStore.userInfo?.userId)
  } finally {
    loading.value = false
  }
}

const startLive = async (id) => {
  await liveApi.startLive(id)
  ElMessage.success('直播已开始')
  loadRooms()
}

const stopLive = async (id) => {
  await ElMessageBox.confirm('确认结束直播？', '提示', { type: 'warning' })
  await liveApi.stopLive(id)
  ElMessage.success('直播已结束')
  loadRooms()
}

const deleteRoom = async (id) => {
  await ElMessageBox.confirm('确认删除该直播间？', '警告', { type: 'error' })
  await liveApi.deleteRoom(id)
  ElMessage.success('已删除')
  loadRooms()
}

onMounted(loadRooms)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h3 { font-size: 18px; font-weight: 700; }
</style>
