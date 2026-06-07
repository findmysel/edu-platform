<template>
  <div class="live-manage">
    <div class="page-header">
      <h3>直播管理</h3>
      <el-input v-model="keyword" placeholder="搜索直播间..." style="width:240px"
        :prefix-icon="Search" clearable @input="handleSearch" />
    </div>
    <el-card>
      <el-table :data="rooms" v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="teacherName" label="主播" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'danger' : row.status === 0 ? 'warning' : 'info'" size="small">
              {{ { 0: '未开始', 1: '直播中', 2: '已结束' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewerCount" label="在线人数" width="100" />
        <el-table-column prop="maxViewerCount" label="最高人数" width="100" />
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ dayjs(row.createTime).format('MM-DD HH:mm') }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="router.push(`/live/${row.id}`)">查看</el-button>
            <el-button v-if="row.status === 1" type="danger" size="small" @click="forceStop(row.id)">强制结束</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total > pageSize" v-model:current-page="pageNum"
        :page-size="pageSize" :total="total" layout="prev, pager, next"
        class="pagination" @current-change="loadRooms" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { liveApi } from '@/api/live'

const router = useRouter()
const loading = ref(false)
const rooms = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(15)
const keyword = ref('')
let searchTimer = null

const loadRooms = async () => {
  loading.value = true
  try {
    const res = await liveApi.getRoomList({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value || undefined })
    rooms.value = res?.records || []
    total.value = res?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => { pageNum.value = 1; loadRooms() }, 400)
}

const forceStop = async (id) => {
  await liveApi.stopLive(id)
  ElMessage.success('已强制结束直播')
  loadRooms()
}

onMounted(loadRooms)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h3 { font-size: 18px; font-weight: 700; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
