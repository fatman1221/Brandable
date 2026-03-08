<template>
  <BaseLayout :menu="menu" role-label="教师端" />
</template>

<script setup>
import BaseLayout from '../components/BaseLayout.vue'

const menu = [
  { path: '/teacher', label: '首页' },
  { path: '/teacher/forum', label: '论坛广场' },
  { path: '/teacher/merchants', label: '青年街服务' },
  { path: '/teacher/schedules', label: '我的课表' },
  { path: '/teacher/grades', label: '成绩管理' },
  { path: '/teacher/exams', label: '考试安排' },
]
</script>
