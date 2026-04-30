<template>
  <div class="panel-card">
    <h2 class="page-title">空教室查询</h2>
    <div class="filters">
      <el-select v-model="weekday" style="width: 120px">
        <el-option v-for="w in [1,2,3,4,5,6,7]" :key="w" :label="`星期${w}`" :value="w" />
      </el-select>
      <el-select v-model="lessonSlot" style="width: 160px">
        <el-option label="1-2" value="1-2" />
        <el-option label="3-4" value="3-4" />
        <el-option label="5-6" value="5-6" />
        <el-option label="7-8" value="7-8" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="rows" stripe>
      <el-table-column prop="building" label="楼栋" />
      <el-table-column prop="room_no" label="教室" />
      <el-table-column prop="capacity" label="容量" />
      <el-table-column prop="room_type" label="类型" />
    </el-table>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import http from '../../api/http'

const rows = ref([])
const weekday = ref(1)
const lessonSlot = ref('1-2')

const load = async () => {
  const res = await http.get('/student/classrooms/empty', { params: { weekday: weekday.value, lessonSlot: lessonSlot.value } })
  rows.value = res.data
}

load()
</script>

<style scoped>
.filters { display: flex; gap: 10px; margin-bottom: 12px; }
</style>
