<template>
  <div class="teacher-resources">
    <div class="page-header">
      <h3>资源管理</h3>
      <el-button type="primary" :icon="Upload" @click="showUpload = true">上传资源</el-button>
    </div>
    <el-card>
      <el-table :data="resources" v-loading="loading" style="width:100%">
        <el-table-column prop="title" label="资源名称" min-width="200" />
        <el-table-column prop="fileType" label="类型" width="80">
          <template #default="{ row }"><el-tag size="small">{{ row.fileType?.toUpperCase() }}</el-tag></template>
        </el-table-column>
        <el-table-column label="文件大小" width="100">
          <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
        </el-table-column>
        <el-table-column prop="downloadCount" label="下载次数" width="100" />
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
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" size="small" plain @click="deleteResource(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 上传对话框 -->
    <el-dialog v-model="showUpload" title="上传资源" width="480px">
      <el-form :model="uploadForm" label-width="80px">
        <el-form-item label="资源标题" required>
          <el-input v-model="uploadForm.title" />
        </el-form-item>
        <el-form-item label="资源描述">
          <el-input v-model="uploadForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="选择文件" required>
          <el-upload :auto-upload="false" :limit="1" :on-change="(f) => selectedFile = f.raw"
            accept=".pdf,.ppt,.pptx,.doc,.docx,.mp4,.jpg,.png">
            <el-button>选择文件</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <el-progress v-if="uploadProgress > 0" :percentage="uploadProgress" style="margin-top:12px" />
      <template #footer>
        <el-button @click="showUpload = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="doUpload">上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { resourceApi } from '@/api/resource'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const resources = ref([])
const showUpload = ref(false)
const uploading = ref(false)
const uploadProgress = ref(0)
const uploadForm = ref({ title: '', description: '' })
const selectedFile = ref(null)

const formatSize = (bytes) => {
  if (!bytes) return '0B'
  if (bytes < 1024) return bytes + 'B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + 'KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / 1024 / 1024).toFixed(1) + 'MB'
  return (bytes / 1024 / 1024 / 1024).toFixed(1) + 'GB'
}

const loadResources = async () => {
  loading.value = true
  try {
    const res = await resourceApi.getList({ pageNum: 1, pageSize: 50 })
    resources.value = (res?.records || []).filter(r => r.uploaderId == userStore.userInfo?.userId)
  } finally {
    loading.value = false
  }
}

const deleteResource = async (id) => {
  await ElMessageBox.confirm('确认删除该资源？', '警告', { type: 'error' })
  await resourceApi.deleteResource(id)
  ElMessage.success('已删除')
  loadResources()
}

const doUpload = async () => {
  if (!uploadForm.value.title.trim()) return ElMessage.warning('请输入资源标题')
  if (!selectedFile.value) return ElMessage.warning('请选择文件')
  const fd = new FormData()
  fd.append('file', selectedFile.value)
  fd.append('title', uploadForm.value.title)
  if (uploadForm.value.description) fd.append('description', uploadForm.value.description)
  uploading.value = true
  uploadProgress.value = 0
  try {
    await resourceApi.upload(fd, (e) => { uploadProgress.value = Math.round((e.loaded / e.total) * 100) })
    ElMessage.success('上传成功')
    showUpload.value = false
    uploadForm.value = { title: '', description: '' }
    selectedFile.value = null
    uploadProgress.value = 0
    loadResources()
  } finally {
    uploading.value = false
  }
}

onMounted(loadResources)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h3 { font-size: 18px; font-weight: 700; }
</style>
