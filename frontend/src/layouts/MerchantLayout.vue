<template>
  <BaseLayout :menu="menu" role-label="商家端" />
</template>

<script setup>
import BaseLayout from '../components/BaseLayout.vue'

const menu = [{ path: '/merchant-center', label: '店铺工作台' }]
</script>
