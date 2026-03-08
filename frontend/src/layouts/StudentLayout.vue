<template>
  <BaseLayout :menu="menu" role-label="学生端" />
</template>

<script setup>
import BaseLayout from '../components/BaseLayout.vue'

const menu = [
  { path: '/student', label: '首页' },
  { path: '/student/forum', label: '论坛广场' },
  { path: '/student/merchants', label: '青年街服务' },
  { path: '/student/grades', label: '成绩查询' },
  { path: '/student/exams', label: '考试查询' },
  { path: '/student/schedules', label: '课表查询' },
  { path: '/student/classrooms', label: '空教室' },
]
</script>
