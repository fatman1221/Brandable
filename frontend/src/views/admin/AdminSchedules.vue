<template>
  <div class="panel-card">
    <h2 class="page-title">排课管理</h2>
    <el-table :data="rows" stripe>
      <el-table-column prop="course_name" label="课程" min-width="180" />
      <el-table-column prop="weekday" label="星期" />
      <el-table-column prop="lesson_slot" label="节次" />
      <el-table-column prop="week_range" label="周次" />
      <el-table-column prop="room_no" label="教室" />
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../../api/http'

const rows = ref([])
onMounted(async () => {
  const res = await http.get('/admin/schedules')
  rows.value = res.data
})
</script>
