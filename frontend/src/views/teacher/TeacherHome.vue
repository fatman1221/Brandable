<template>
  <div class="dashboard">
    <section class="panel-card welcome">
      <div>
        <h2>你好，{{ auth.user?.fullName || '老师' }}</h2>
        <p>你可以在这里快速处理课程安排、成绩录入和近期监考任务。</p>
      </div>
      <div class="quick">
        <router-link to="/teacher/schedules" class="q">我的课表</router-link>
        <router-link to="/teacher/grades" class="q">成绩管理</router-link>
        <router-link to="/teacher/exams" class="q">考试安排</router-link>
        <router-link to="/teacher/forum" class="q">论坛广场</router-link>
      </div>
    </section>

    <section class="panel-card">
      <h3 class="block-title">待办中心</h3>
      <div class="todo-grid">
        <router-link class="todo-item" to="/teacher/schedules">
          <strong>{{ todo.todaySchedules || 0 }}</strong>
          <span>今日排课</span>
        </router-link>
        <router-link class="todo-item" to="/teacher/exams">
          <strong>{{ todo.upcomingExams14 || 0 }}</strong>
          <span>14天内监考</span>
        </router-link>
        <router-link class="todo-item" to="/teacher/forum">
          <strong>{{ todo.forumNotifications || 0 }}</strong>
          <span>论坛互动</span>
        </router-link>
        <router-link class="todo-item" to="/teacher/merchants">
          <strong>{{ todo.pendingReservations || 0 }}</strong>
          <span>待处理预约</span>
        </router-link>
      </div>
    </section>

    <section class="panel-card">
      <h3 class="block-title">本学期授课与排课</h3>
      <el-table :data="schedules" stripe>
        <el-table-column prop="course_name" label="课程" min-width="170" />
        <el-table-column prop="weekday" label="星期" width="90" />
        <el-table-column prop="lesson_slot" label="节次" width="90" />
        <el-table-column prop="room_no" label="教室" width="120" />
        <el-table-column prop="week_range" label="周次" width="120" />
      </el-table>
      <el-empty v-if="!schedules.length" description="当前学期暂无排课" />
    </section>

    <section class="panel-card">
      <h3 class="block-title">近期监考任务（未来 14 天）</h3>
      <el-table :data="upcomingExams" stripe>
        <el-table-column prop="exam_name" label="考试名称" min-width="180" />
        <el-table-column prop="course_name" label="课程" min-width="170" />
        <el-table-column prop="exam_time" label="时间" min-width="180" />
        <el-table-column prop="room_no" label="考场" width="120" />
      </el-table>
      <el-empty v-if="!upcomingExams.length" description="未来14天暂无监考安排" />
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
const terms = ref([])
const activeTerm = ref('')
const schedules = ref([])
const exams = ref([])
const notifications = ref([])
const todo = ref({})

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
  const termRes = await http.get('/meta/terms')
  terms.value = termRes.data || []
  activeTerm.value = terms.value[0] || ''
  const [s, e, n, t] = await Promise.all([
    http.get('/teacher/schedules', { params: { term: activeTerm.value || null } }),
    http.get('/teacher/exams', { params: { term: activeTerm.value || null } }),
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
