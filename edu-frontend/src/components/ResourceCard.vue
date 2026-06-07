<template>
  <div class="resource-card" @click="$emit('click')">
    <div class="resource-icon">
      <el-icon :size="36" :color="iconColor"><component :is="iconName" /></el-icon>
    </div>
    <div class="resource-info">
      <h4 class="resource-title" :title="resource.title">{{ resource.title }}</h4>
      <div class="resource-meta">
        <span><el-icon><Document /></el-icon> {{ resource.fileType?.toUpperCase() }}</span>
        <span><el-icon><Download /></el-icon> {{ resource.downloadCount }}</span>
      </div>
      <div class="resource-uploader">{{ resource.uploaderName }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ resource: Object })
defineEmits(['click'])

const iconName = computed(() => {
  const t = props.resource.fileType
  if (['mp4', 'avi', 'mov'].includes(t)) return 'VideoCamera'
  if (['pdf'].includes(t)) return 'Document'
  if (['ppt', 'pptx'].includes(t)) return 'PresentationFile'
  if (['jpg', 'jpeg', 'png'].includes(t)) return 'Picture'
  return 'Files'
})

const iconColor = computed(() => {
  const t = props.resource.fileType
  if (['mp4', 'avi'].includes(t)) return '#e6a23c'
  if (['pdf'].includes(t)) return '#f56c6c'
  if (['ppt', 'pptx'].includes(t)) return '#ff7043'
  return '#409EFF'
})
</script>

<style scoped>
.resource-card {
  background: #fff; border-radius: 8px; padding: 16px; cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); transition: transform 0.2s, box-shadow 0.2s;
  display: flex; gap: 12px; align-items: flex-start;
}
.resource-card:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(0,0,0,0.1); }
.resource-icon { flex-shrink: 0; width: 48px; height: 48px; display: flex; align-items: center; justify-content: center; background: #f5f7fa; border-radius: 8px; }
.resource-title { font-size: 14px; font-weight: 600; margin-bottom: 6px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 140px; }
.resource-meta { display: flex; gap: 12px; font-size: 12px; color: #909399; align-items: center; }
.resource-meta span { display: flex; align-items: center; gap: 3px; }
.resource-uploader { font-size: 12px; color: #c0c4cc; margin-top: 4px; }
</style>
