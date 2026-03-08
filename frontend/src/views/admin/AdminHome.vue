<template>
  <div class="panel-card">
    <h2 class="page-title">管理仪表盘</h2>
    <el-row :gutter="12">
      <el-col :span="8" v-for="card in cards" :key="card.title">
        <div class="kpi">
          <div class="label">{{ card.title }}</div>
          <div class="value">{{ card.value }}</div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
const cards = [
  { title: '在线模块', value: '认证 / 教务 / 青年街 / 论坛' },
  { title: '角色体系', value: 'student / teacher / admin' },
  { title: '初始测试账号', value: '3 个（密码统一 123456）' },
]
</script>

<style scoped>
.kpi { border: 1px solid var(--line); border-radius: 10px; padding: 12px; background: #fff; }
.label { color: var(--text-sub); margin-bottom: 8px; }
.value { font-weight: 600; }
</style>
