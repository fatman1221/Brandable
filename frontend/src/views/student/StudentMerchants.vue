<template>
  <div class="panel-card">
    <div class="head-line">
      <h2 class="page-title">青年街服务中心</h2>
      <el-button @click="loadMyReservations">刷新我的预约</el-button>
    </div>

    <el-tabs v-model="tab">
      <el-tab-pane label="商户列表" name="merchants">
        <div class="merchant-grid">
          <div class="m-card" v-for="m in merchants" :key="m.id">
            <div class="head">
              <div class="name">{{ m.name }}</div>
              <el-tag type="success" effect="plain">{{ m.type_name }}</el-tag>
            </div>
            <div class="line">营业时间：{{ m.business_hours }}</div>
            <div class="line">电话：{{ m.phone }}</div>
            <div class="line">地址：{{ m.address }}</div>
            <div class="actions">
              <el-button type="primary" plain size="small" @click="openReserve(m)">预约</el-button>
              <el-button size="small" @click="openReview(m)">评价</el-button>
              <el-button size="small" @click="openMerchantReviews(m)">查看评价</el-button>
              <el-button size="small" type="success" plain @click="toggleFavorite(m)">
                {{ favoriteIds.has(m.id) ? '取消收藏' : '收藏商户' }}
              </el-button>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="我的预约" name="reservations">
        <el-table :data="myReservations" stripe>
          <el-table-column prop="merchant_name" label="商户" min-width="160" />
          <el-table-column prop="reserve_time" label="预约时间" min-width="160" />
          <el-table-column prop="people_count" label="人数" width="80" />
          <el-table-column prop="remark" label="备注" min-width="180" />
          <el-table-column prop="status" label="状态" width="110" />
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="我的常用商户" name="favorites">
        <el-table :data="myFavorites" stripe>
          <el-table-column prop="name" label="商户" min-width="160" />
          <el-table-column prop="type_name" label="类型" width="120" />
          <el-table-column prop="phone" label="电话" min-width="130" />
          <el-table-column prop="address" label="地址" min-width="180" />
          <el-table-column prop="business_hours" label="营业时间" min-width="130" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>

  <el-dialog v-model="reserveVisible" :title="`预约：${currentMerchant?.name || ''}`" width="520px">
    <el-form :model="reserveForm" label-width="90px">
      <el-form-item label="预约时间"><el-input v-model="reserveForm.reserveTime" placeholder="如 2026-03-12 18:30" /></el-form-item>
      <el-form-item label="人数"><el-input-number v-model="reserveForm.peopleCount" :min="1" :max="20" /></el-form-item>
      <el-form-item label="备注"><el-input v-model="reserveForm.remark" type="textarea" :rows="3" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="reserveVisible = false">取消</el-button>
      <el-button type="primary" @click="submitReserve">提交预约</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="reviewVisible" :title="`评价：${currentMerchant?.name || ''}`" width="520px">
    <el-form :model="reviewForm" label-width="90px">
      <el-form-item label="评分"><el-rate v-model="reviewForm.rating" :max="5" /></el-form-item>
      <el-form-item label="内容"><el-input v-model="reviewForm.content" type="textarea" :rows="4" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="reviewVisible = false">取消</el-button>
      <el-button type="primary" @click="submitReview">提交评价</el-button>
    </template>
  </el-dialog>

  <el-drawer v-model="reviewsVisible" :title="`${currentMerchant?.name || ''} 的评价`" size="42%">
    <div class="review-list">
      <div class="review-item" v-for="r in merchantReviews" :key="r.id">
        <div class="rv-head">
          <span>{{ r.author }}</span>
          <el-rate :model-value="Number(r.rating)" disabled />
        </div>
        <div class="rv-content">{{ r.content }}</div>
        <div class="rv-time">{{ r.created_at }}</div>
      </div>
    </div>
  </el-drawer>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'

const tab = ref('merchants')
const merchants = ref([])
const myReservations = ref([])
const myFavorites = ref([])
const merchantReviews = ref([])
const currentMerchant = ref(null)
const favoriteIds = ref(new Set())

const reserveVisible = ref(false)
const reviewVisible = ref(false)
const reviewsVisible = ref(false)

const reserveForm = reactive({ reserveTime: '', peopleCount: 2, remark: '' })
const reviewForm = reactive({ rating: 5, content: '' })

const loadMerchants = async () => {
  const res = await http.get('/merchants')
  merchants.value = res.data
}

const loadMyReservations = async () => {
  const res = await http.get('/reservations/my')
  myReservations.value = res.data
}

const loadMyFavorites = async () => {
  const res = await http.get('/merchant-favorites/my')
  myFavorites.value = res.data || []
  favoriteIds.value = new Set((res.data || []).map((x) => x.id))
}

const openReserve = (merchant) => {
  currentMerchant.value = merchant
  reserveForm.reserveTime = ''
  reserveForm.peopleCount = 2
  reserveForm.remark = ''
  reserveVisible.value = true
}

const submitReserve = async () => {
  if (!reserveForm.reserveTime) {
    ElMessage.warning('请输入预约时间')
    return
  }
  await http.post('/reservations', {
    merchantId: currentMerchant.value.id,
    reserveTime: reserveForm.reserveTime,
    peopleCount: reserveForm.peopleCount,
    remark: reserveForm.remark,
  })
  reserveVisible.value = false
  tab.value = 'reservations'
  await loadMyReservations()
  ElMessage.success('预约已提交')
}

const openReview = (merchant) => {
  currentMerchant.value = merchant
  reviewForm.rating = 5
  reviewForm.content = ''
  reviewVisible.value = true
}

const submitReview = async () => {
  if (!reviewForm.content.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }
  await http.post('/reviews', {
    merchantId: currentMerchant.value.id,
    rating: reviewForm.rating,
    content: reviewForm.content,
  })
  reviewVisible.value = false
  ElMessage.success('评价成功')
}

const openMerchantReviews = async (merchant) => {
  currentMerchant.value = merchant
  const res = await http.get(`/merchants/${merchant.id}/reviews`)
  merchantReviews.value = res.data
  reviewsVisible.value = true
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
  await loadMyFavorites()
}

const init = async () => {
  await Promise.all([loadMerchants(), loadMyReservations(), loadMyFavorites()])
}

init()
</script>

<style scoped>
.head-line { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.merchant-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
.m-card { border: 1px solid var(--line); border-radius: 12px; padding: 12px; background: #fff; }
.head { display: flex; align-items: center; justify-content: space-between; gap: 8px; margin-bottom: 10px; }
.name { font-weight: 700; }
.line { color: var(--text-sub); font-size: 13px; margin-bottom: 5px; }
.actions { margin-top: 10px; display: flex; gap: 8px; flex-wrap: wrap; }
.review-list { display: grid; gap: 10px; }
.review-item { border: 1px solid #e2e8f0; border-radius: 10px; padding: 10px; }
.rv-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px; }
.rv-content { line-height: 1.6; color: #334155; }
.rv-time { margin-top: 6px; color: var(--text-sub); font-size: 12px; }
@media (max-width: 980px) { .merchant-grid { grid-template-columns: 1fr; } }
</style>
