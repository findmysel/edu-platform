<template>
  <div class="resource-detail" v-loading="loading">
    <template v-if="resource">
      <el-breadcrumb separator="/" style="margin-bottom:16px">
        <el-breadcrumb-item :to="{ path: '/resources' }">资源中心</el-breadcrumb-item>
        <el-breadcrumb-item>{{ resource.title }}</el-breadcrumb-item>
      </el-breadcrumb>

      <el-card>
        <div class="detail-header">
          <div class="file-icon">
            <el-icon :size="64" :color="iconColor"><component :is="iconName" /></el-icon>
          </div>
          <div class="detail-info">
            <h2>{{ resource.title }}</h2>
            <div class="meta-row">
              <el-tag size="small">{{ resource.fileType?.toUpperCase() }}</el-tag>
              <span><el-icon><User /></el-icon> {{ resource.uploaderName }}</span>
              <span><el-icon><Download /></el-icon> {{ resource.downloadCount }} 次下载</span>
              <span><el-icon><View /></el-icon> {{ resource.viewCount }} 次浏览</span>
              <span><el-icon><Calendar /></el-icon> {{ formatTime(resource.createTime) }}</span>
            </div>
            <p class="description">{{ resource.description || '暂无描述' }}</p>
            <div class="detail-actions">
              <el-button type="primary" :icon="Download" @click="handleDownload">立即下载</el-button>
              <el-button :icon="Star" @click="handleFavorite">收藏</el-button>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 推荐资源 -->
      <div class="recommend-section">
        <h3>相关推荐</h3>
        <div class="resource-grid">
          <ResourceCard v-for="r in recommendations" :key="r.id" :resource="r"
            @click="router.push(`/resources/${r.id}`)" />
        </div>
      </div>
    </template>
    <el-empty v-else-if="!loading" description="资源不存在" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Download, Star } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { resourceApi } from '@/api/resource'
import { useUserStore } from '@/stores/user'
import ResourceCard from '@/components/ResourceCard.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(true)
const resource = ref(null)
const recommendations = ref([])

const iconName = computed(() => {
  const t = resource.value?.fileType
  if (['mp4'].includes(t)) return 'VideoCamera'
  if (['pdf'].includes(t)) return 'Document'
  if (['ppt', 'pptx'].includes(t)) return 'Memo'
  return 'Files'
})
const iconColor = computed(() => {
  const t = resource.value?.fileType
  if (['mp4'].includes(t)) return '#e6a23c'
  if (['pdf'].includes(t)) return '#f56c6c'
  return '#409EFF'
})

const formatTime = (t) => t ? dayjs(t).format('YYYY-MM-DD') : ''

const handleDownload = async () => {
  if (!userStore.isLoggedIn) return ElMessage.warning('请先登录')
  try {
    const url = await resourceApi.getDownloadUrl(route.params.id)
    window.open(url, '_blank')
  } catch {}
}

const handleFavorite = async () => {
  if (!userStore.isLoggedIn) return ElMessage.warning('请先登录')
  await resourceApi.recordBehavior({ resourceId: route.params.id, behaviorType: 2 })
  ElMessage.success('已收藏')
}

onMounted(async () => {
  try {
    resource.value = await resourceApi.getDetail(route.params.id)
    recommendations.value = await resourceApi.getRecommendations({ limit: 4 }) || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.detail-header { display: flex; gap: 24px; }
.file-icon { flex-shrink: 0; width: 100px; height: 100px; display: flex; align-items: center; justify-content: center; background: #f5f7fa; border-radius: 12px; }
.detail-info { flex: 1; }
.detail-info h2 { font-size: 22px; font-weight: 700; margin-bottom: 12px; }
.meta-row { display: flex; align-items: center; gap: 16px; flex-wrap: wrap; margin-bottom: 12px; font-size: 14px; color: #606266; }
.meta-row span { display: flex; align-items: center; gap: 4px; }
.description { color: #606266; margin-bottom: 16px; line-height: 1.6; }
.detail-actions { display: flex; gap: 12px; }
.recommend-section { margin-top: 32px; }
.recommend-section h3 { font-size: 18px; font-weight: 700; margin-bottom: 16px; }
.resource-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 16px; }
</style>
