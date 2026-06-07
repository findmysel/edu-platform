<template>
  <div class="home">
    <!-- Banner -->
    <div class="banner">
      <div class="banner-content">
        <h1>在线教育直播互动平台</h1>
        <p>实时直播授课 · 互动答题 · 资源共享 · 个性化推荐</p>
        <div class="banner-btns">
          <el-button type="primary" size="large" @click="router.push('/live')">进入直播广场</el-button>
          <el-button size="large" plain @click="router.push('/resources')">浏览资源中心</el-button>
        </div>
      </div>
    </div>

    <!-- 正在直播 -->
    <section class="section">
      <div class="section-header">
        <h2>🔴 正在直播</h2>
        <el-button link @click="router.push('/live')">查看全部 →</el-button>
      </div>
      <div v-if="liveRooms.length" class="room-grid">
        <LiveRoomCard v-for="room in liveRooms" :key="room.id" :room="room" @click="router.push(`/live/${room.id}`)" />
      </div>
      <el-empty v-else description="暂无正在直播" />
    </section>

    <!-- 推荐资源 -->
    <section class="section">
      <div class="section-header">
        <h2>📚 推荐资源</h2>
        <el-button link @click="router.push('/resources')">查看全部 →</el-button>
      </div>
      <div v-if="resources.length" class="resource-grid">
        <ResourceCard v-for="r in resources" :key="r.id" :resource="r" @click="router.push(`/resources/${r.id}`)" />
      </div>
      <el-empty v-else description="暂无推荐资源" />
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { liveApi } from '@/api/live'
import { resourceApi } from '@/api/resource'
import LiveRoomCard from '@/components/LiveRoomCard.vue'
import ResourceCard from '@/components/ResourceCard.vue'

const router = useRouter()
const liveRooms = ref([])
const resources = ref([])

onMounted(async () => {
  try {
    const liveRes = await liveApi.getRoomList({ pageNum: 1, pageSize: 6, status: 1 })
    liveRooms.value = liveRes?.records || []
  } catch {}
  try {
    resources.value = await resourceApi.getRecommendations({ limit: 8 }) || []
  } catch {}
})
</script>

<style scoped>
.banner {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  color: #fff;
  padding: 80px 40px;
  border-radius: 12px;
  text-align: center;
  margin-bottom: 40px;
}
.banner h1 { font-size: 36px; font-weight: 700; margin-bottom: 16px; }
.banner p { font-size: 18px; color: rgba(255,255,255,0.8); margin-bottom: 32px; }
.banner-btns { display: flex; justify-content: center; gap: 16px; }
.section { margin-bottom: 40px; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.section-header h2 { font-size: 20px; font-weight: 700; }
.room-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 20px; }
.resource-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 16px; }
</style>
