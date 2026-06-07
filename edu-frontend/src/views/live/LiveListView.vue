<template>
  <div class="live-list">
    <div class="page-header">
      <h2>直播广场</h2>
      <el-input v-model="keyword" placeholder="搜索直播间..." clearable style="width:280px"
        :prefix-icon="Search" @input="handleSearch" />
    </div>

    <!-- 状态筛选 -->
    <div class="filter-bar">
      <el-radio-group v-model="statusFilter" @change="loadRooms">
        <el-radio-button :value="null">全部</el-radio-button>
        <el-radio-button :value="1"><span class="live-dot"></span> 直播中</el-radio-button>
        <el-radio-button :value="0">即将开始</el-radio-button>
        <el-radio-button :value="2">已结束</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 直播间列表 -->
    <div v-loading="loading">
      <div v-if="rooms.length" class="room-grid">
        <LiveRoomCard v-for="room in rooms" :key="room.id" :room="room"
          @click="router.push(`/live/${room.id}`)" />
      </div>
      <el-empty v-else description="暂无直播间" />
    </div>

    <el-pagination
      v-if="total > pageSize"
      v-model:current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      layout="prev, pager, next"
      class="pagination"
      @current-change="loadRooms"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { liveApi } from '@/api/live'
import LiveRoomCard from '@/components/LiveRoomCard.vue'

const router = useRouter()
const loading = ref(false)
const rooms = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const keyword = ref('')
const statusFilter = ref(null)
let searchTimer = null

const loadRooms = async () => {
  loading.value = true
  try {
    const res = await liveApi.getRoomList({
      pageNum: pageNum.value, pageSize: pageSize.value,
      status: statusFilter.value, keyword: keyword.value || undefined
    })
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

onMounted(loadRooms)
</script>

<style scoped>
.live-list { min-height: 400px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h2 { font-size: 22px; font-weight: 700; }
.filter-bar { margin-bottom: 24px; }
.live-dot { display: inline-block; width: 8px; height: 8px; border-radius: 50%; background: #f56c6c; margin-right: 4px; animation: blink 1s infinite; }
@keyframes blink { 0%,100% { opacity: 1; } 50% { opacity: 0.3; } }
.room-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 20px; }
.pagination { margin-top: 32px; display: flex; justify-content: center; }
</style>
