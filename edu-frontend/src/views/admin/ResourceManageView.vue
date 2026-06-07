<template>
  <div class="resource-manage">
    <div class="page-header">
      <h3>资源审核</h3>
      <el-radio-group v-model="statusFilter" @change="loadResources">
        <el-radio-button :value="0">待审核</el-radio-button>
        <el-radio-button :value="1">已通过</el-radio-button>
        <el-radio-button :value="2">已拒绝</el-radio-button>
      </el-radio-group>
    </div>
    <el-card>
      <el-table :data="resources" v-loading="loading" style="width:100%">
        <el-table-column prop="title" label="资源名称" min-width="200" />
        <el-table-column prop="uploaderName" label="上传者" width="120" />
        <el-table-column prop="fileType" label="类型" width="80">
          <template #default="{ row }"><el-tag size="small">{{ row.fileType?.toUpperCase() }}</el-tag></template>
        </el-table-column>
        <el-table-column label="文件大小" width="100">
          <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 0 ? 'warning' : 'danger'" size="small">
              {{ { 0: '待审核', 1: '已通过', 2: '已拒绝' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上传时间" width="140">
          <template #default="{ row }">{{ dayjs(row.createTime).format('MM-DD HH:mm') }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" size="small" @click="approve(row.id, 1)">通过</el-button>
              <el-button type="danger" size="small" plain @click="approve(row.id, 2)">拒绝</el-button>
            </template>
            <el-button v-else size="small" @click="approve(row.id, 0)">重审</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total > pageSize" v-model:current-page="pageNum"
        :page-size="pageSize" :total="total" layout="prev, pager, next"
        class="pagination" @current-change="loadResources" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { resourceApi } from '@/api/resource'

const loading = ref(false)
const resources = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(15)
const statusFilter = ref(0)

const formatSize = (bytes) => {
  if (!bytes) return '0B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + 'KB'
  return (bytes / 1024 / 1024).toFixed(1) + 'MB'
}

const loadResources = async () => {
  loading.value = true
  try {
    const res = await resourceApi.getList({ pageNum: pageNum.value, pageSize: pageSize.value })
    const all = res?.records || []
    resources.value = all.filter(r => r.status === statusFilter.value)
    total.value = resources.value.length
  } finally {
    loading.value = false
  }
}

const approve = async (id, status) => {
  await resourceApi.approve(id, status)
  ElMessage.success({ 0: '已重置为待审核', 1: '已通过审核', 2: '已拒绝' }[status])
  loadResources()
}

onMounted(loadResources)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h3 { font-size: 18px; font-weight: 700; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
