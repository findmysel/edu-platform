<template>
  <div class="resource-list">
    <div class="page-header">
      <h2>资源中心</h2>
      <div class="header-actions">
        <el-input v-model="keyword" placeholder="搜索资源..." clearable style="width:240px"
          :prefix-icon="Search" @input="handleSearch" />
        <el-button v-if="userStore.isLoggedIn" type="primary" :icon="Upload" @click="showUpload = true">
          上传资源
        </el-button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filter-bar">
      <el-radio-group v-model="fileTypeFilter" @change="loadResources">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="pdf">PDF</el-radio-button>
        <el-radio-button value="ppt">PPT</el-radio-button>
        <el-radio-button value="mp4">视频</el-radio-button>
        <el-radio-button value="doc">文档</el-radio-button>
      </el-radio-group>
    </div>

    <div v-loading="loading">
      <div v-if="resources.length" class="resource-grid">
        <ResourceCard v-for="r in resources" :key="r.id" :resource="r" @click="router.push(`/resources/${r.id}`)" />
      </div>
      <el-empty v-else description="暂无资源" />
    </div>

    <el-pagination v-if="total > pageSize" v-model:current-page="pageNum"
      :page-size="pageSize" :total="total" layout="prev, pager, next"
      class="pagination" @current-change="loadResources" />

    <!-- 上传对话框 -->
    <el-dialog v-model="showUpload" title="上传资源" width="480px">
      <el-form :model="uploadForm" label-width="80px">
        <el-form-item label="资源标题" required>
          <el-input v-model="uploadForm.title" placeholder="请输入资源标题" />
        </el-form-item>
        <el-form-item label="资源描述">
          <el-input v-model="uploadForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="选择文件" required>
          <el-upload ref="uploadRef" :auto-upload="false" :limit="1" :on-change="handleFileChange" accept=".pdf,.ppt,.pptx,.doc,.docx,.mp4,.jpg,.png">
            <el-button>选择文件</el-button>
            <template #tip><div class="el-upload__tip">支持 PDF/PPT/DOC/MP4/图片，单个文件≤500MB</div></template>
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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Upload } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { resourceApi } from '@/api/resource'
import ResourceCard from '@/components/ResourceCard.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const resources = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(16)
const keyword = ref('')
const fileTypeFilter = ref('')
const showUpload = ref(false)
const uploading = ref(false)
const uploadProgress = ref(0)
const uploadForm = ref({ title: '', description: '' })
const selectedFile = ref(null)
let searchTimer = null

const loadResources = async () => {
  loading.value = true
  try {
    const res = await resourceApi.getList({
      pageNum: pageNum.value, pageSize: pageSize.value,
      keyword: keyword.value || undefined, fileType: fileTypeFilter.value || undefined
    })
    resources.value = res?.records || []
    total.value = res?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => { pageNum.value = 1; loadResources() }, 400)
}

const handleFileChange = (file) => { selectedFile.value = file.raw }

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
    await resourceApi.upload(fd, (e) => {
      uploadProgress.value = Math.round((e.loaded / e.total) * 100)
    })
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
.page-header h2 { font-size: 22px; font-weight: 700; }
.header-actions { display: flex; gap: 12px; }
.filter-bar { margin-bottom: 24px; }
.resource-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 16px; }
.pagination { margin-top: 32px; display: flex; justify-content: center; }
</style>
