<template>
  <div class="app-shell">
    <header class="top-nav">
      <div class="brand-wrap">
        <div class="logo-dot"></div>
        <div class="brand-text">工大青年街</div>
        <span class="role-chip">{{ roleLabel }}</span>
      </div>
      <el-menu
        mode="horizontal"
        :default-active="route.path"
        :router="true"
        class="nav-menu"
        background-color="transparent"
        text-color="#334155"
        active-text-color="#0d9488"
      >
        <el-menu-item v-for="item in menu" :key="item.path" :index="item.path">{{ item.label }}</el-menu-item>
      </el-menu>
      <div class="user-actions">
        <span class="user-name">{{ auth.user?.fullName }}</span>
        <el-badge :value="Number(todo.forumNotifications || 0)" :hidden="Number(todo.forumNotifications || 0) === 0">
          <router-link class="todo-link" :to="forumPath">互动</router-link>
        </el-badge>
        <el-badge :value="Number(todo.pendingReservations || 0)" :hidden="Number(todo.pendingReservations || 0) === 0">
          <router-link class="todo-link" :to="merchantPath">预约</router-link>
        </el-badge>
        <el-button type="primary" plain @click="onLogout">退出</el-button>
      </div>
    </header>

    <main class="page-container">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import http from '../api/http'

defineProps({
  roleLabel: { type: String, required: true },
  menu: { type: Array, required: true },
})

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const todo = reactive({ forumNotifications: 0, pendingReservations: 0 })
const rolePrefix = computed(() => auth.role || 'student')
const forumPath = computed(() => (auth.role === 'merchant' ? '/merchant-center' : `/${rolePrefix.value}/forum`))
const merchantPath = computed(() => (auth.role === 'merchant' ? '/merchant-center' : `/${rolePrefix.value}/merchants`))
let timer = null

const loadTodo = async () => {
  try {
    const res = await http.get('/todo/summary')
    Object.assign(todo, res.data || {})
  } catch (_e) {
    // silent: keep layout usable even if todo API temporarily unavailable
  }
}

const onLogout = () => {
  auth.logout()
  router.push('/login')
}

onMounted(() => {
  loadTodo()
  timer = setInterval(loadTodo, 60000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
}

.top-nav {
  position: sticky;
  top: 0;
  z-index: 40;
  backdrop-filter: blur(8px);
  background: rgba(248, 250, 252, 0.92);
  border-bottom: 1px solid var(--line);
  display: grid;
  grid-template-columns: 280px 1fr 220px;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
}

.brand-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: linear-gradient(135deg, #0d9488, #14b8a6);
  box-shadow: 0 0 0 6px #ccfbf1;
}

.brand-text {
  font-size: 18px;
  font-weight: 700;
}

.role-chip {
  font-size: 12px;
  padding: 3px 8px;
  border: 1px solid #99f6e4;
  border-radius: 999px;
  color: #0f766e;
  background: #ecfeff;
}

.nav-menu {
  border-bottom: none;
  justify-content: center;
}

.user-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

.todo-link {
  color: #0e8c74;
  text-decoration: none;
  font-size: 13px;
  padding: 3px 8px;
  border-radius: 999px;
  background: #ecfdf8;
}

.user-name {
  color: var(--text-sub);
  font-size: 13px;
}

.page-container {
  max-width: 1240px;
  margin: 16px auto;
  padding: 0 14px 18px;
}

@media (max-width: 980px) {
  .top-nav {
    grid-template-columns: 1fr;
    padding: 8px 10px;
  }
  .nav-menu {
    overflow-x: auto;
    justify-content: flex-start;
  }
  .user-actions {
    justify-content: space-between;
  }
}
</style>
