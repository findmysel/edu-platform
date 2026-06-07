<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="sidebar">
      <div class="sidebar-logo">
        <el-icon size="22" color="#fff"><Setting /></el-icon>
        <span>管理后台</span>
      </div>
      <el-menu :default-active="route.path" router>
        <el-menu-item index="/admin">
          <el-icon><DataBoard /></el-icon><span>数据总览</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon><span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/live">
          <el-icon><VideoCameraFilled /></el-icon><span>直播管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/resources">
          <el-icon><Folder /></el-icon><span>资源审核</span>
        </el-menu-item>
        <el-menu-item index="/">
          <el-icon><House /></el-icon><span>返回首页</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <span class="page-title">{{ route.meta.title }}</span>
        <div class="header-right">
          <el-avatar :size="32">{{ userStore.userInfo?.nickname?.[0] }}</el-avatar>
          <span>{{ userStore.userInfo?.nickname }}</span>
        </div>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
const route = useRoute()
const userStore = useUserStore()
</script>

<style scoped>
.admin-layout { min-height: 100vh; }
.sidebar { background: #141414; }
.sidebar-logo {
  height: 60px; display: flex; align-items: center; gap: 8px;
  padding: 0 20px; color: #fff; font-weight: 700; font-size: 15px;
}
.el-menu { border-right: none; background: #141414; }
:deep(.el-menu-item) { color: rgba(255,255,255,0.65); }
:deep(.el-menu-item.is-active), :deep(.el-menu-item:hover) { color: #fff; background: #1677ff !important; }
.admin-header {
  background: #fff; display: flex; align-items: center; justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08); padding: 0 24px;
}
.page-title { font-size: 16px; font-weight: 600; }
.header-right { display: flex; align-items: center; gap: 8px; }
.admin-main { background: #f5f7fa; padding: 24px; min-height: calc(100vh - 60px); }
</style>
