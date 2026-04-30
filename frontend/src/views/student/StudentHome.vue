<template>
  <div class="dashboard">
    <section class="panel-card welcome">
      <div>
        <h2>你好，{{ auth.user?.fullName || '同学' }}</h2>
        <p>今天是第 {{ weekdayCn }}，{{ auth.user?.department || '-' }} / {{ auth.user?.className || '-' }} / 学号 {{ auth.user?.studentNo || '-' }}</p>
      </div>
      <div class="quick">
        <router-link to="/student/schedules" class="q">课表查询</router-link>
        <router-link to="/student/exams" class="q">考试查询</router-link>
        <router-link to="/student/forum" class="q">论坛广场</router-link>
        <router-link to="/student/merchants" class="q">青年街服务</router-link>
      </div>
    </section>

    <section class="panel-card">
      <h3 class="block-title">待办中心</h3>
      <div class="todo-grid">
        <router-link class="todo-item" to="/student/schedules">
          <strong>{{ todo.todayCourses || 0 }}</strong>
          <span>今日课程</span>
        </router-link>
        <router-link class="todo-item" to="/student/exams">
          <strong>{{ todo.upcomingExams14 || 0 }}</strong>
          <span>14天内考试</span>
        </router-link>
        <router-link class="todo-item" to="/student/forum">
          <strong>{{ todo.forumNotifications || 0 }}</strong>
          <span>论坛互动</span>
        </router-link>
        <router-link class="todo-item" to="/student/merchants">
          <strong>{{ todo.pendingReservations || 0 }}</strong>
          <span>待处理预约</span>
        </router-link>
      </div>
    </section>

    <section class="panel-card">
      <h3 class="block-title">今日课程</h3>
      <el-table :data="todayCourses" stripe>
        <el-table-column prop="lesson_slot" label="节次" width="100" />
        <el-table-column prop="course_name" label="课程" min-width="180" />
        <el-table-column prop="room_no" label="教室" width="120" />
        <el-table-column prop="week_range" label="周次" width="120" />
      </el-table>
      <el-empty v-if="!todayCourses.length" description="今天暂无课程" />
    </section>

    <section class="panel-card">
      <h3 class="block-title">最近考试（未来 14 天）</h3>
      <el-table :data="upcomingExams" stripe>
        <el-table-column prop="exam_name" label="考试名称" min-width="180" />
        <el-table-column prop="course_name" label="课程" min-width="160" />
        <el-table-column prop="exam_time" label="时间" min-width="180" />
        <el-table-column prop="room_no" label="考场" width="120" />
      </el-table>
      <el-empty v-if="!upcomingExams.length" description="最近14天暂无考试" />
    </section>

    <section class="panel-card">
      <h3 class="block-title">论坛互动通知</h3>
      <el-table :data="notifications" stripe>
        <el-table-column prop="post_title" label="帖子" min-width="190" />
        <el-table-column prop="replier" label="回复人" width="120" />
        <el-table-column prop="content" label="回复内容" min-width="220" />
        <el-table-column prop="created_at" label="时间" width="170" />
      </el-table>
      <el-empty v-if="!notifications.length" description="暂无新的互动通知" />
    </section>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import http from '../../api/http'
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()
const schedules = ref([])
const exams = ref([])
const notifications = ref([])
const todo = ref({})

const weekday = new Date().getDay() === 0 ? 7 : new Date().getDay()
const weekdayMap = ['一', '二', '三', '四', '五', '六', '日']
const weekdayCn = `周${weekdayMap[weekday - 1]}`

const todayCourses = computed(() =>
  schedules.value
    .filter((x) => Number(x.weekday) === weekday)
    .sort((a, b) => String(a.lesson_slot).localeCompare(String(b.lesson_slot), 'zh'))
)

const upcomingExams = computed(() => {
  const now = new Date()
  const next14 = new Date(now)
  next14.setDate(now.getDate() + 14)
  return exams.value
    .filter((x) => {
      const t = new Date(x.exam_time)
      return t >= now && t <= next14
    })
    .sort((a, b) => new Date(a.exam_time) - new Date(b.exam_time))
})

const load = async () => {
  const [s, e, n, t] = await Promise.all([
    http.get('/student/schedules'),
    http.get('/student/exams'),
    http.get('/forum/my/notifications'),
    http.get('/todo/summary'),
  ])
  schedules.value = s.data || []
  exams.value = e.data || []
  notifications.value = n.data || []
  todo.value = t.data || {}
}

load()
</script>

<style scoped>
.dashboard {
  display: grid;
  gap: 14px;
}

.welcome {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

h2 {
  margin: 0 0 6px;
}

.welcome p {
  margin: 0;
  color: var(--text-sub);
}

.quick {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  width: 360px;
}

.q {
  text-decoration: none;
  text-align: center;
  padding: 8px 10px;
  border-radius: 10px;
  border: 1px solid #cbe8df;
  background: #f2fbf8;
  color: #0d7b67;
  font-weight: 600;
}

.block-title {
  margin: 0 0 10px;
  font-size: 16px;
}

.todo-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.todo-item {
  text-decoration: none;
  border: 1px solid #d7ebe4;
  border-radius: 10px;
  padding: 10px;
  background: #f7fdfb;
  color: #0d7b67;
}

.todo-item strong {
  display: block;
  font-size: 24px;
}

.todo-item span {
  font-size: 13px;
}
</style>
