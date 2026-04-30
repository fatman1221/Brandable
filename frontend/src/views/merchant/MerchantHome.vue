<template>
  <div class="panel-card">
    <h2 class="page-title">店铺工作台</h2>
    <el-tabs v-model="tab">
      <el-tab-pane label="店铺预约" name="reservations">
        <el-table :data="reservations" stripe>
          <el-table-column prop="user_name" label="预约人" width="120" />
          <el-table-column prop="student_no" label="学号" width="120" />
          <el-table-column prop="reserve_time" label="预约时间" min-width="170" />
          <el-table-column prop="people_count" label="人数" width="90" />
          <el-table-column prop="remark" label="备注" min-width="180" />
          <el-table-column prop="status" label="状态" width="100" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="店铺评价" name="reviews">
        <el-table :data="reviews" stripe>
          <el-table-column prop="author" label="用户" width="120" />
          <el-table-column prop="rating" label="评分" width="90" />
          <el-table-column prop="content" label="评价内容" min-width="240" />
          <el-table-column prop="created_at" label="时间" min-width="160" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import http from '../../api/http'

const tab = ref('reservations')
const reservations = ref([])
const reviews = ref([])

const load = async () => {
  const res = await http.get('/merchant/dashboard')
  reservations.value = res.data.reservations || []
  reviews.value = res.data.reviews || []
}

load()
</script>
