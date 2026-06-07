<template>
  <div class="profile">
    <el-row :gutter="24">
      <el-col :span="8">
        <el-card class="profile-card">
          <div class="avatar-section">
            <el-avatar :src="form.avatar" :size="80">{{ form.nickname?.[0] || 'U' }}</el-avatar>
            <h3>{{ form.nickname }}</h3>
            <el-tag type="info" size="small">{{ { STUDENT: '学生', TEACHER: '教师', ADMIN: '管理员' }[userStore.role] }}</el-tag>
          </div>
          <el-divider />
          <div class="profile-stats">
            <div class="stat-item"><div class="sv">{{ report.totalLiveRooms || 0 }}</div><div class="sl">观看课程</div></div>
            <div class="stat-item"><div class="sv">{{ formatDuration(report.totalWatchDuration) }}</div><div class="sl">学习时长</div></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card header="编辑个人信息">
          <el-form :model="form" label-width="80px" size="large">
            <el-form-item label="头像URL">
              <el-input v-model="form.avatar" placeholder="请输入头像图片URL" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="form.nickname" placeholder="请输入昵称" maxlength="50" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="个人简介">
              <el-input v-model="form.bio" type="textarea" :rows="3" placeholder="介绍一下自己..." maxlength="200" show-word-limit />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="saveProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card header="修改密码" style="margin-top:20px">
          <el-form :model="pwdForm" label-width="100px" size="large">
            <el-form-item label="原密码">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="changingPwd" @click="changePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { userApi } from '@/api/user'
import { analyticsApi } from '@/api/analytics'

const userStore = useUserStore()
const saving = ref(false)
const changingPwd = ref(false)
const report = ref({})

const form = reactive({
  nickname: userStore.userInfo?.nickname || '',
  phone: '',
  email: '',
  avatar: userStore.userInfo?.avatar || '',
  bio: ''
})

const pwdForm = reactive({ oldPassword: '', newPassword: '' })

const formatDuration = (seconds) => {
  if (!seconds) return '0分钟'
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  return h > 0 ? `${h}小时` : `${m}分钟`
}

const saveProfile = async () => {
  saving.value = true
  try {
    await userApi.updateUserInfo(form)
    userStore.setUserInfo({ ...userStore.userInfo, nickname: form.nickname, avatar: form.avatar })
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) return ElMessage.warning('请填写密码')
  changingPwd.value = true
  try {
    await userApi.changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
  } finally {
    changingPwd.value = false
  }
}

onMounted(async () => {
  try {
    const info = await userApi.getUserInfo()
    Object.assign(form, { nickname: info.nickname, phone: info.phone, email: info.email, avatar: info.avatar, bio: info.bio })
    report.value = await analyticsApi.getStudentReport()
  } catch {}
})
</script>

<style scoped>
.avatar-section { text-align: center; padding: 16px 0; }
.avatar-section h3 { margin: 12px 0 8px; font-size: 18px; }
.profile-stats { display: flex; justify-content: space-around; padding: 8px 0; }
.stat-item { text-align: center; }
.sv { font-size: 22px; font-weight: 700; color: #409EFF; }
.sl { font-size: 12px; color: #909399; margin-top: 4px; }
</style>
