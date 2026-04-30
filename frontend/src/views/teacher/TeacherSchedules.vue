<template>
  <div class="panel-card">
    <h2 class="page-title">我的课表</h2>
    <div class="toolbar">
      <el-select v-model="term" placeholder="请选择学期" style="width: 260px" @change="load">
        <el-option v-for="t in terms" :key="t" :label="t" :value="t" />
      </el-select>
    </div>

    <el-empty v-if="!term" description="请先选择学期" />
    <el-button v-if="term" type="primary" style="margin-bottom:10px" @click="openCreate">新增排课</el-button>
    <el-table v-if="term" :data="rows" stripe>
      <el-table-column prop="course_name" label="课程" min-width="180" />
      <el-table-column prop="weekday" label="星期" />
      <el-table-column prop="lesson_slot" label="节次" />
      <el-table-column prop="week_range" label="周次" />
      <el-table-column prop="room_no" label="教室" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <el-button link type="primary" @click="openEdit(row)">修改</el-button>
          <el-button link type="danger" @click="removeSchedule(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
  <el-dialog v-model="editorVisible" :title="editingId ? '修改排课' : '新增排课'" width="540px">
    <el-form :model="editor" label-width="90px">
      <el-form-item label="课程">
        <el-select v-model="editor.courseId" style="width:100%" :disabled="!!editingId">
          <el-option v-for="o in options" :key="o.course_id" :value="o.course_id" :label="`${o.course_name}(${o.term})`" />
        </el-select>
      </el-form-item>
      <el-form-item label="教室ID"><el-input-number v-model="editor.classroomId" :min="1" /></el-form-item>
      <el-form-item label="星期"><el-input-number v-model="editor.weekday" :min="1" :max="7" /></el-form-item>
      <el-form-item label="节次"><el-select v-model="editor.lessonSlot"><el-option label="1-2" value="1-2" /><el-option label="3-4" value="3-4" /><el-option label="5-6" value="5-6" /><el-option label="7-8" value="7-8" /></el-select></el-form-item>
      <el-form-item label="周次"><el-input v-model="editor.weekRange" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="editorVisible = false">取消</el-button>
      <el-button type="primary" @click="saveSchedule">保存</el-button>
    </template>
  </el-dialog>
  <el-drawer v-model="detailVisible" title="课程详情与学生管理" size="55%">
    <div style="display:flex; gap:8px; margin-bottom:10px">
      <el-input v-model="studentKeyword" placeholder="输入学号搜索学生" style="width:240px" />
      <el-button @click="searchStudents">搜索</el-button>
    </div>
    <el-table :data="searchRows" stripe>
      <el-table-column prop="student_no" label="学号" width="120" />
      <el-table-column prop="full_name" label="姓名" width="120" />
      <el-table-column prop="class_name" label="班级" />
      <el-table-column label="操作" width="100"><template #default="{ row }"><el-button link type="primary" @click="addStudent(row)">加入课程</el-button></template></el-table-column>
    </el-table>
    <h4>当前课程学生</h4>
    <el-table :data="detailStudents" stripe>
      <el-table-column prop="student_no" label="学号" width="120" />
      <el-table-column prop="full_name" label="姓名" width="120" />
      <el-table-column prop="score" label="测试/考试成绩" />
      <el-table-column prop="gpa" label="绩点" width="100" />
      <el-table-column label="操作" width="100"><template #default="{ row }"><el-button link type="danger" @click="removeStudent(row)">移除</el-button></template></el-table-column>
    </el-table>
  </el-drawer>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'

const terms = ref([])
const term = ref('')
const rows = ref([])
const options = ref([])
const editorVisible = ref(false)
const detailVisible = ref(false)
const editingId = ref(0)
const current = ref(null)
const detailStudents = ref([])
const studentKeyword = ref('')
const searchRows = ref([])
const editor = reactive({ courseId: null, classroomId: 1, weekday: 1, lessonSlot: '1-2', weekRange: '1-16' })

const loadTerms = async () => {
  const res = await http.get('/meta/terms')
  terms.value = res.data
}

const load = async () => {
  if (!term.value) {
    rows.value = []
    return
  }
  const res = await http.get('/teacher/schedules', { params: { term: term.value } })
  rows.value = res.data
  const op = await http.get('/teacher/schedule-options', { params: { term: term.value } })
  options.value = op.data || []
}
const openCreate = () => {
  editingId.value = 0
  Object.assign(editor, { courseId: options.value[0]?.course_id || null, classroomId: 1, weekday: 1, lessonSlot: '1-2', weekRange: '1-16' })
  editorVisible.value = true
}
const openEdit = (row) => {
  editingId.value = row.id
  Object.assign(editor, { courseId: row.course_id, classroomId: row.classroom_id || 1, weekday: row.weekday, lessonSlot: row.lesson_slot, weekRange: row.week_range })
  editorVisible.value = true
}
const saveSchedule = async () => {
  const payload = { ...editor, term: term.value }
  if (editingId.value) await http.put(`/teacher/schedules/${editingId.value}`, payload)
  else await http.post('/teacher/schedules', payload)
  editorVisible.value = false
  await load()
  ElMessage.success('保存成功')
}
const removeSchedule = async (row) => {
  await http.delete(`/teacher/schedules/${row.id}`)
  await load()
}
const openDetail = async (row) => {
  current.value = row
  detailVisible.value = true
  const res = await http.get('/teacher/course-students', { params: { courseId: row.course_id, term: term.value } })
  detailStudents.value = res.data || []
}
const searchStudents = async () => {
  if (!studentKeyword.value.trim()) return
  const res = await http.get('/teacher/students/search', { params: { keyword: studentKeyword.value } })
  searchRows.value = res.data || []
}
const addStudent = async (row) => {
  await http.post('/teacher/course-students', { courseId: current.value.course_id, term: term.value, studentId: row.student_id })
  await openDetail(current.value)
}
const removeStudent = async (row) => {
  await http.delete('/teacher/course-students', { params: { courseId: current.value.course_id, term: term.value, studentId: row.student_id } })
  await openDetail(current.value)
}

loadTerms()
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
</style>
