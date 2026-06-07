<template>
  <div class="create-live">
    <el-card header="创建直播间" style="max-width:640px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="large">
        <el-form-item label="直播标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入直播间标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="直播简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入直播间简介" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="封面图片" prop="coverUrl">
          <el-input v-model="form.coverUrl" placeholder="请输入封面图片URL（选填）" />
        </el-form-item>
        <el-form-item label="预定时间" prop="scheduledTime">
          <el-date-picker v-model="form.scheduledTime" type="datetime" placeholder="选择直播预定时间"
            format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="选择分类" style="width:100%">
            <el-option label="数学" value="math" />
            <el-option label="语文" value="chinese" />
            <el-option label="英语" value="english" />
            <el-option label="编程" value="programming" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="handleCreate">创建直播间</el-button>
          <el-button size="large" @click="router.push('/teacher')">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 推流地址展示 -->
    <el-card v-if="createdRoom" header="直播间已创建 - 推流信息" style="max-width:640px;margin-top:20px">
      <el-alert type="success" title="直播间创建成功！使用以下推流地址进行推流" :closable="false" style="margin-bottom:16px" />
      <el-descriptions :column="1" border>
        <el-descriptions-item label="推流地址（RTMP）">
          <el-input :value="createdRoom.pushUrl" readonly>
            <template #append>
              <el-button @click="copyText(createdRoom.pushUrl)">复制</el-button>
            </template>
          </el-input>
        </el-descriptions-item>
        <el-descriptions-item label="拉流地址（FLV）">
          <el-input :value="createdRoom.pullUrl" readonly>
            <template #append>
              <el-button @click="copyText(createdRoom.pullUrl)">复制</el-button>
            </template>
          </el-input>
        </el-descriptions-item>
      </el-descriptions>
      <div style="margin-top:16px">
        <el-button type="primary" @click="router.push(`/live/${createdRoom.id}`)">进入直播间</el-button>
        <el-button @click="router.push('/teacher/live/manage')">直播管理</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { liveApi } from '@/api/live'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const createdRoom = ref(null)

const form = reactive({ title: '', description: '', coverUrl: '', scheduledTime: '', categoryId: '' })
const rules = { title: [{ required: true, message: '请输入直播标题', trigger: 'blur' }] }

const handleCreate = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    createdRoom.value = await liveApi.createRoom(form)
    ElMessage.success('直播间创建成功')
  } finally {
    loading.value = false
  }
}

const copyText = (text) => {
  navigator.clipboard.writeText(text).then(() => ElMessage.success('已复制'))
}
</script>

<style scoped>
.create-live { max-width: 700px; }
</style>
