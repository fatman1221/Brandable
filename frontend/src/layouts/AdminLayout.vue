<template>
  <BaseLayout :menu="menu" role-label="管理后台" />
</template>

<script setup>
import BaseLayout from '../components/BaseLayout.vue'

const menu = [
  { path: '/admin', label: '仪表盘' },
  { path: '/admin/users', label: '用户管理' },
  { path: '/admin/courses', label: '课程管理' },
  { path: '/admin/schedules', label: '排课管理' },
  { path: '/admin/merchants', label: '商户管理' },
  { path: '/admin/forum-posts', label: '论坛管理' },
]
</script>
