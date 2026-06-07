<template>
  <el-container class="main-layout">
    <!-- 顶部导航 -->
    <el-header class="header">
      <div class="header-inner">
        <div class="logo" @click="router.push('/')">
          <el-icon size="28" color="#409EFF"><VideoPlay /></el-icon>
          <span>在线教育平台</span>
        </div>
        <el-menu mode="horizontal" :default-active="activeMenu" router class="nav-menu" :ellipsis="false">
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/live">直播广场</el-menu-item>
          <el-menu-item index="/resources">资源中心</el-menu-item>
          <el-menu-item v-if="userStore.isTeacher || userStore.isAdmin" index="/teacher">工作台</el-menu-item>
          <el-menu-item v-if="userStore.isAdmin" index="/admin">管理后台</el-menu-item>
        </el-menu>
        <div class="header-right">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
            <el-icon size="20" style="cursor:pointer" @click="showNotifications = true"><Bell /></el-icon>
          </el-badge>
          <template v-if="userStore.isLoggedIn">
            <el-dropdown @command="handleCommand">
              <div class="user-avatar">
                <el-avatar :src="userStore.userInfo?.avatar" :size="34">
                  {{ userStore.userInfo?.nickname?.[0] || 'U' }}
                </el-avatar>
                <span>{{ userStore.userInfo?.nickname }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="my-courses">我的课程</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="router.push('/login')">登录</el-button>
            <el-button @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <!-- 主内容 -->
    <el-main class="main-content">
      <router-view />
    </el-main>

    <!-- 通知抽屉 -->
    <el-drawer v-model="showNotifications" title="通知消息" size="360px">
      <div v-for="n in notifications" :key="n.id" class="notification-item" :class="{ unread: !n.isRead }">
        <div class="notification-title">{{ n.title }}</div>
        <div class="notification-content">{{ n.content }}</div>
        <div class="notification-time">{{ n.createTime }}</div>
      </div>
      <el-empty v-if="notifications.length === 0" description="暂无通知" />
    </el-drawer>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { notificationApi } from '@/api/notification'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const unreadCount = ref(0)
const showNotifications = ref(false)
const notifications = ref([])

const activeMenu = computed(() => route.path)

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' }).then(() => {
      userStore.logout()
      router.push('/login')
    })
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'my-courses') {
    router.push('/my-courses')
  }
}

onMounted(async () => {
  if (userStore.isLoggedIn) {
    try {
      unreadCount.value = await notificationApi.getUnreadCount()
      const res = await notificationApi.getList({ pageNum: 1, pageSize: 10 })
      notifications.value = res?.records || []
    } catch {}
  }
})
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  flex-direction: column;
}

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,0,0,0.1);
  position: sticky;
  top: 0;
  z-index: 100;
  padding: 0;
  height: 60px;
}

.header-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 18px;
  font-weight: 700;
  color: #409EFF;
  white-space: nowrap;
}

.nav-menu {
  flex: 1;
  border-bottom: none;
  height: 60px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
  white-space: nowrap;
}

.notification-badge {
  cursor: pointer;
}

.user-avatar {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.main-content {
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  padding: 24px;
}

.notification-item {
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  border-radius: 4px;
  margin-bottom: 8px;
}

.notification-item.unread {
  background: #ecf5ff;
}

.notification-title {
  font-weight: 600;
  margin-bottom: 4px;
}

.notification-content {
  font-size: 13px;
  color: #606266;
}

.notification-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
