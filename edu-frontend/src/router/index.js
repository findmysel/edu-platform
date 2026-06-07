import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/LoginView.vue'),
    meta: { title: '登录', guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/RegisterView.vue'),
    meta: { title: '注册', guest: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/home/HomeView.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'live',
        name: 'LiveList',
        component: () => import('@/views/live/LiveListView.vue'),
        meta: { title: '直播广场' }
      },
      {
        path: 'live/:id',
        name: 'LiveRoom',
        component: () => import('@/views/live/LiveRoomView.vue'),
        meta: { title: '直播间', requiresAuth: true }
      },
      {
        path: 'resources',
        name: 'ResourceList',
        component: () => import('@/views/resource/ResourceListView.vue'),
        meta: { title: '资源中心' }
      },
      {
        path: 'resources/:id',
        name: 'ResourceDetail',
        component: () => import('@/views/resource/ResourceDetailView.vue'),
        meta: { title: '资源详情' }
      },
      {
        path: 'my-courses',
        name: 'MyCourses',
        component: () => import('@/views/student/MyCoursesView.vue'),
        meta: { title: '我的课程', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/ProfileView.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  },
  {
    path: '/teacher',
    component: () => import('@/layouts/TeacherLayout.vue'),
    meta: { requiresAuth: true, role: 'TEACHER' },
    children: [
      {
        path: '',
        name: 'TeacherDashboard',
        component: () => import('@/views/teacher/DashboardView.vue'),
        meta: { title: '教师工作台' }
      },
      {
        path: 'live/create',
        name: 'CreateLive',
        component: () => import('@/views/teacher/CreateLiveView.vue'),
        meta: { title: '创建直播' }
      },
      {
        path: 'live/manage',
        name: 'ManageLive',
        component: () => import('@/views/teacher/ManageLiveView.vue'),
        meta: { title: '直播管理' }
      },
      {
        path: 'resources',
        name: 'TeacherResources',
        component: () => import('@/views/teacher/ResourcesView.vue'),
        meta: { title: '资源管理' }
      },
      {
        path: 'analytics',
        name: 'TeacherAnalytics',
        component: () => import('@/views/teacher/AnalyticsView.vue'),
        meta: { title: '教学数据' }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/DashboardView.vue'),
        meta: { title: '管理后台' }
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManageView.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'live',
        name: 'AdminLive',
        component: () => import('@/views/admin/LiveManageView.vue'),
        meta: { title: '直播管理' }
      },
      {
        path: 'resources',
        name: 'AdminResources',
        component: () => import('@/views/admin/ResourceManageView.vue'),
        meta: { title: '资源审核' }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 在线教育平台` : '在线教育平台'

  const userStore = useUserStore()
  const isLoggedIn = !!userStore.token

  if (to.meta.requiresAuth && !isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.guest && isLoggedIn) {
    next({ name: 'Home' })
  } else {
    next()
  }
})

export default router
