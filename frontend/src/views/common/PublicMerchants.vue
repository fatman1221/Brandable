<template>
  <div class="public-merchant-page">
    <header class="public-nav-shell">
      <div class="public-nav">
        <div class="public-brand">
          <span class="dot"></span>
          青年街商户服务
        </div>
        <nav class="public-nav-links">
          <router-link to="/" class="public-nav-link">首页</router-link>
          <router-link to="/forum" class="public-nav-link">论坛</router-link>
          <router-link to="/merchant" class="public-nav-link" :class="{ active: route.path === '/merchant' }">商户</router-link>
          <router-link to="/login" class="public-nav-link active">{{ auth.isAuthed ? "进入系统" : "登录" }}</router-link>
        </nav>
      </div>
    </header>

    <main class="page-main">
      <section class="hero panel-card">
        <img src="https://images.unsplash.com/photo-1491553895911-0055eca6402d?auto=format&fit=crop&w=1800&q=80" alt="merchant" />
        <div class="hero-mask">
          <p class="kicker">Youth Street Service</p>
          <h1>校园周边商户一站式浏览与预约</h1>
          <p>公开查看商户服务、营业时间、评价数据；预约操作需要登录后进行。</p>
        </div>
      </section>

      <section class="tools panel-card">
        <el-input v-model="keyword" placeholder="搜索商户名称" clearable style="max-width: 280px" />
        <el-select v-model="typeFilter" clearable placeholder="筛选类型" style="width: 180px">
          <el-option v-for="t in types" :key="t" :label="t" :value="t" />
        </el-select>
        <div class="summary">共 {{ filteredRows.length }} 家商户</div>
      </section>

      <section class="merchant-grid">
        <article class="merchant-card panel-card" v-for="m in filteredRows" :key="m.id">
          <div class="head">
            <h3>{{ m.name }}</h3>
            <span class="type">{{ m.type_name }}</span>
          </div>
          <div class="line"><span>营业时间</span>{{ m.business_hours }}</div>
          <div class="line"><span>联系电话</span>{{ m.phone }}</div>
          <div class="line"><span>商户地址</span>{{ m.address }}</div>
          <div class="actions">
            <el-button type="primary" plain @click="reserve(m)">预约</el-button>
            <el-button @click="openReviews(m)">查看评价</el-button>
            <el-button @click="copyPhone(m.phone)">复制电话</el-button>
            <el-button @click="openMap(m)">地图</el-button>
            <el-button v-if="auth.isAuthed" type="success" plain @click="toggleFavorite(m)">
              {{ favoriteIds.has(m.id) ? '取消收藏' : '收藏商户' }}
            </el-button>
          </div>
        </article>
      </section>
    </main>

    <el-dialog v-model="reviewVisible" :title="`评价 - ${activeMerchant?.name || ''}`" width="620px">
      <div class="review-list" v-if="reviews.length">
        <article class="review-item" v-for="r in reviews" :key="r.id">
          <div class="r-head">
            <span>{{ r.author }}</span>
            <span>{{ r.created_at }}</span>
          </div>
          <div class="r-score">评分：{{ r.rating }}/5</div>
          <p>{{ r.content }}</p>
        </article>
      </div>
      <el-empty v-else description="暂无评价" />
      <template #footer>
        <el-button @click="reviewVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { useAuthStore } from '../../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const rows = ref([])
const reviews = ref([])
const reviewVisible = ref(false)
const activeMerchant = ref(null)
const keyword = ref('')
const typeFilter = ref('')
const favoriteIds = ref(new Set())

const types = computed(() => Array.from(new Set(rows.value.map((x) => x.type_name).filter(Boolean))))

const filteredRows = computed(() =>
  rows.value.filter((x) => {
    const byKeyword = !keyword.value || String(x.name).toLowerCase().includes(keyword.value.trim().toLowerCase())
    const byType = !typeFilter.value || x.type_name === typeFilter.value
    return byKeyword && byType
  })
)

const load = async () => {
  const tasks = [http.get('/merchants')]
  if (auth.isAuthed) tasks.push(http.get('/merchant-favorites/my'))
  const [merchantRes, favRes] = await Promise.all(tasks)
  rows.value = merchantRes.data || []
  if (favRes) {
    favoriteIds.value = new Set((favRes.data || []).map((x) => x.id))
  }
}

const reserve = () => {
  if (!auth.isAuthed) {
    ElMessage.info('预约需要登录，请先登录')
    router.push('/login')
    return
  }
  if (auth.role === 'student' || auth.role === 'teacher') {
    router.push(`/${auth.role}/merchants`)
    return
  }
  if (auth.role === 'merchant') {
    router.push('/merchant-center')
    return
  }
  ElMessage.info('管理员不支持前台预约，请使用学生/教师/商家账号')
}

const openReviews = async (merchant) => {
  activeMerchant.value = merchant
  const res = await http.get(`/merchants/${merchant.id}/reviews`)
  reviews.value = res.data || []
  reviewVisible.value = true
}

const copyPhone = async (phone) => {
  if (!phone) {
    ElMessage.warning('该商户暂无联系电话')
    return
  }
  try {
    await navigator.clipboard.writeText(String(phone))
    ElMessage.success('电话已复制')
  } catch {
    ElMessage.warning('复制失败，请手动复制')
  }
}

const openMap = (merchant) => {
  const q = encodeURIComponent(`${merchant.name} ${merchant.address || ''}`)
  window.open(`https://map.baidu.com/search/${q}`, '_blank')
}

const toggleFavorite = async (merchant) => {
  const res = await http.post(`/merchant-favorites/${merchant.id}/toggle`)
  if (res.data.favorited) {
    favoriteIds.value.add(merchant.id)
    ElMessage.success('已收藏')
  } else {
    favoriteIds.value.delete(merchant.id)
    ElMessage.success('已取消收藏')
  }
}

load()
</script>

<style scoped>
.public-merchant-page {
  min-height: 100vh;
}

.page-main {
  max-width: var(--page-max);
  margin: 16px auto 0;
  padding: 0 14px 24px;
  display: grid;
  gap: 12px;
}

.hero {
  padding: 0;
  overflow: hidden;
  border-radius: 16px;
  position: relative;
}

.hero img {
  width: 100%;
  height: 320px;
  object-fit: cover;
}

.hero-mask {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  color: #fff;
  padding: 24px 24px 26px;
  background: linear-gradient(180deg, rgba(5, 19, 21, 0.05) 0%, rgba(5, 19, 21, 0.76) 100%);
}

.kicker {
  margin: 0 0 8px;
  font-size: 12px;
  letter-spacing: 0.09em;
  text-transform: uppercase;
}

h1 {
  margin: 0;
  font-size: 34px;
}

.hero-mask p {
  margin: 10px 0 0;
  line-height: 1.75;
  max-width: 720px;
}

.tools {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.summary {
  margin-left: auto;
  color: #60707d;
  font-size: 13px;
}

.merchant-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.merchant-card {
  display: grid;
  gap: 8px;
  background: linear-gradient(160deg, #fbfefd 0%, #ffffff 100%);
}

.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
}

.head h3 {
  margin: 0;
}

.type {
  display: inline-block;
  font-size: 12px;
  color: #0e8c74;
  background: #e7f7f1;
  border-radius: 999px;
  padding: 3px 8px;
}

.line {
  display: grid;
  grid-template-columns: 76px 1fr;
  gap: 6px;
  color: #44505d;
  font-size: 13px;
}

.line span {
  color: #6b7683;
}

.actions {
  margin-top: 4px;
  display: flex;
  gap: 8px;
}

.review-list {
  max-height: 420px;
  overflow: auto;
  display: grid;
  gap: 8px;
}

.review-item {
  border: 1px solid #dbe8e3;
  border-radius: 8px;
  padding: 10px;
}

.r-head {
  display: flex;
  justify-content: space-between;
  color: #6b7683;
  font-size: 12px;
}

.r-score {
  margin-top: 4px;
  color: #0a5f4e;
  font-size: 13px;
  font-weight: 600;
}

.review-item p {
  margin: 6px 0 0;
  line-height: 1.7;
}

</style>
