<template>
  <div class="panel-card">
    <div class="top-row">
      <h2 class="page-title">论坛管理</h2>
      <el-button plain type="primary" @click="load">刷新</el-button>
    </div>

    <el-table :data="rows" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="260" />
      <el-table-column prop="author" label="作者" width="120" />
      <el-table-column prop="status" label="状态" width="120" />
      <el-table-column prop="created_at" label="创建时间" min-width="180" />
      <el-table-column label="审核" width="180">
        <template #default="{ row }">
          <el-button type="success" link @click="setStatus(row, 'NORMAL')">通过</el-button>
          <el-button type="danger" link @click="setStatus(row, 'DELETED')">下架</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'

const rows = ref([])

const load = async () => {
  const res = await http.get('/admin/forum/posts')
  rows.value = res.data
}

const setStatus = async (row, status) => {
  await http.put(`/admin/forum/posts/${row.id}`, { status })
  ElMessage.success('状态已更新')
  load()
}

load()
</script>

<style scoped>
.top-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
</style>
