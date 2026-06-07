<template>
  <el-container class="teacher-layout">
    <el-aside width="220px" class="sidebar">
      <div class="sidebar-logo" @click="router.push('/')">
        <el-icon size="22" color="#409EFF"><VideoPlay /></el-icon>
        <span>教师工作台</span>
      </div>
      <el-menu :default-active="route.path" router>
        <el-menu-item index="/teacher">
          <el-icon><DataBoard /></el-icon><span>工作台概览</span>
        </el-menu-item>
        <el-menu-item index="/teacher/live/create">
          <el-icon><Plus /></el-icon><span>创建直播</span>
        </el-menu-item>
        <el-menu-item index="/teacher/live/manage">
          <el-icon><VideoCameraFilled /></el-icon><span>直播管理</span>
        </el-menu-item>
        <el-menu-item index="/teacher/resources">
          <el-icon><Folder /></el-icon><span>资源管理</span>
        </el-menu-item>
        <el-menu-item index="/teacher/analytics">
          <el-icon><TrendCharts /></el-icon><span>教学数据</span>
        </el-menu-item>
        <el-menu-item index="/">
          <el-icon><House /></el-icon><span>返回首页</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="teacher-header">
        <span class="page-title">{{ route.meta.title }}</span>
        <div class="header-right">
          <el-avatar :src="userStore.userInfo?.avatar" :size="32">{{ userStore.userInfo?.nickname?.[0] }}</el-avatar>
          <span>{{ userStore.userInfo?.nickname }}</span>
        </div>
      </el-header>
      <el-main class="teacher-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
</script>

<style scoped>
.teacher-layout { min-height: 100vh; }
.sidebar { background: #001529; }
.sidebar-logo {
  height: 60px; display: flex; align-items: center; gap: 8px;
  padding: 0 20px; cursor: pointer; color: #fff; font-weight: 700; font-size: 15px;
}
.el-menu { border-right: none; background: #001529; }
:deep(.el-menu-item) { color: rgba(255,255,255,0.7); }
:deep(.el-menu-item.is-active), :deep(.el-menu-item:hover) { color: #fff; background: #1890ff !important; }
.teacher-header {
  background: #fff; display: flex; align-items: center; justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0,0,0,0.1); padding: 0 24px;
}
.page-title { font-size: 16px; font-weight: 600; }
.header-right { display: flex; align-items: center; gap: 8px; }
.teacher-main { background: #f5f7fa; padding: 24px; min-height: calc(100vh - 60px); }
</style>
