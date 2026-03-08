<template>
  <div class="panel-card">
    <h2 class="page-title">成绩查询</h2>
    <div class="toolbar">
      <el-select v-model="term" placeholder="请选择学期" style="width: 260px" @change="load">
        <el-option v-for="t in terms" :key="t" :label="t" :value="t" />
      </el-select>
    </div>

    <el-empty v-if="!term" description="请先选择学期" />
    <el-table v-else :data="rows" stripe>
      <el-table-column prop="course_name" label="课程" min-width="180" />
      <el-table-column prop="term" label="学期" />
      <el-table-column prop="score" label="成绩" />
      <el-table-column prop="gpa" label="绩点" />
      <el-table-column prop="published" label="已发布" />
    </el-table>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import http from '../../api/http'

const terms = ref([])
const term = ref('')
const rows = ref([])

const loadTerms = async () => {
  const res = await http.get('/meta/terms')
  terms.value = res.data
}

const load = async () => {
  if (!term.value) {
    rows.value = []
    return
  }
  const res = await http.get('/student/grades', { params: { term: term.value } })
  rows.value = res.data
}

loadTerms()
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
</style>
