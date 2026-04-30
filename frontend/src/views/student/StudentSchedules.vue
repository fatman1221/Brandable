<template>
  <div class="panel-card">
    <h2 class="page-title">课表查询</h2>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="按课程名搜索并加入课程" style="width: 280px" />
      <el-button type="primary" plain @click="searchCourses">搜索可选课程</el-button>
    </div>
    <div class="timetable-wrap">
      <table class="timetable">
        <thead>
          <tr>
            <th class="slot-col">节次</th>
            <th v-for="d in weekdays" :key="d.value">{{ d.label }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="slot in lessonSlots" :key="slot">
            <td class="slot-col">{{ slot }}</td>
            <td v-for="d in weekdays" :key="`${d.value}-${slot}`">
              <div v-if="getCellCourses(d.value, slot).length" class="cell-list">
                <div v-for="c in getCellCourses(d.value, slot)" :key="c.id" class="course-card">
                  <div class="course-name">{{ c.course_name }}</div>
                  <div class="course-meta">教师：{{ c.teacher_name || '-' }}</div>
                  <div class="course-meta">教室：{{ c.room_no || '-' }}</div>
                  <div class="course-meta">周次：{{ c.week_range }}</div>
                </div>
              </div>
              <span v-else class="empty-text">-</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <el-dialog v-model="visible" title="加入课程" width="700px">
      <el-table :data="available" stripe>
        <el-table-column prop="course_no" label="编号" width="120" />
        <el-table-column prop="course_name" label="课程" min-width="160" />
        <el-table-column prop="teacher_name" label="教师" min-width="120" />
        <el-table-column prop="term" label="学期" width="140" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click="joinCourse(row)">加入</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'

const rows = ref([])
const keyword = ref('')
const visible = ref(false)
const available = ref([])
const weekdays = [
  { label: '周一', value: 1 },
  { label: '周二', value: 2 },
  { label: '周三', value: 3 },
  { label: '周四', value: 4 },
  { label: '周五', value: 5 },
]
const lessonSlots = ['1-2', '3-4', '5-6', '7-8', '9-10']

const load = async () => {
  const res = await http.get('/student/schedules')
  rows.value = res.data
}

const searchCourses = async () => {
  const res = await http.get('/student/courses/available', { params: { keyword: keyword.value || null } })
  available.value = res.data || []
  visible.value = true
}

const joinCourse = async (row) => {
  await http.post('/student/courses/join', { courseId: row.id, term: row.term })
  ElMessage.success('加课成功')
  await load()
}

const getCellCourses = (weekday, slot) =>
  rows.value.filter((r) => Number(r.weekday) === weekday && String(r.lesson_slot) === slot)

onMounted(async () => {
  await load()
})
</script>

<style scoped>
.toolbar { margin-bottom: 12px; display: flex; gap: 10px; }
.timetable-wrap { overflow-x: auto; }
.timetable {
  width: 100%;
  border-collapse: collapse;
  border: 1px solid #e5e7eb;
  table-layout: fixed;
}
.timetable th, .timetable td {
  border: 1px solid #e5e7eb;
  vertical-align: top;
  padding: 8px;
}
.slot-col {
  width: 90px;
  text-align: center;
  font-weight: 600;
  background: #f8fafc;
}
.cell-list { display: grid; gap: 8px; }
.course-card {
  border: 1px solid #dbeafe;
  background: #f8fbff;
  border-radius: 8px;
  padding: 6px 8px;
}
.course-name { font-weight: 600; margin-bottom: 4px; }
.course-meta { font-size: 12px; color: #64748b; line-height: 1.5; }
.empty-text { color: #94a3b8; }
</style>
