<template>
  <div class="user-manage">
    <div class="page-header">
      <h3>用户管理</h3>
      <el-input v-model="keyword" placeholder="搜索用户..." style="width:240px" :prefix-icon="Search"
        clearable @input="handleSearch" />
    </div>
    <el-card>
      <el-table :data="users" v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : row.role === 'TEACHER' ? 'warning' : 'info'" size="small">
              {{ { STUDENT: '学生', TEACHER: '教师', ADMIN: '管理员' }[row.role] || row.role }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">{{ row.createTime ? dayjs(row.createTime).format('YYYY-MM-DD') : '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-select v-model="row.role" size="small" style="width:90px" @change="(val) => changeRole(row.id, val)">
              <el-option label="学生" value="STUDENT" />
              <el-option label="教师" value="TEACHER" />
              <el-option label="管理员" value="ADMIN" />
            </el-select>
            <el-button :type="row.status === 1 ? 'danger' : 'success'" size="small" plain
              @click="toggleStatus(row)" style="margin-left:8px">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total > pageSize" v-model:current-page="pageNum"
        :page-size="pageSize" :total="total" layout="prev, pager, next"
        class="pagination" @current-change="loadUsers" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { userApi } from '@/api/user'

const loading = ref(false)
const users = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(15)
const keyword = ref('')
let searchTimer = null

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await userApi.getUserList({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value || undefined })
    users.value = res?.records || []
    total.value = res?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => { pageNum.value = 1; loadUsers() }, 400)
}

const changeRole = async (userId, roleCode) => {
  await userApi.assignRole({ userId, roleCode })
  ElMessage.success('角色已更新')
}

const toggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  await userApi.updateStatus({ userId: row.id, status: newStatus })
  row.status = newStatus
  ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
}

onMounted(loadUsers)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h3 { font-size: 18px; font-weight: 700; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
