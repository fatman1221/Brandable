<template>
  <div class="panel-card">
    <div class="top-row">
      <h2 class="page-title">课程管理</h2>
      <el-button type="primary" @click="openCreate">新增课程</el-button>
    </div>

    <el-table :data="rows" stripe>
      <el-table-column prop="course_no" label="课程编号" />
      <el-table-column prop="course_name" label="课程名称" min-width="200" />
      <el-table-column prop="credit" label="学分" width="90" />
      <el-table-column prop="term" label="学期" width="130" />
      <el-table-column prop="teacher_name" label="任课教师" width="140" />
      <el-table-column label="操作" width="90">
        <template #default="{ row }"><el-button type="primary" link @click="openEdit(row)">编辑</el-button></template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" :title="editingId ? '编辑课程' : '新增课程'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="课程编号"><el-input v-model="form.courseNo" /></el-form-item>
        <el-form-item label="课程名称"><el-input v-model="form.courseName" /></el-form-item>
        <el-form-item label="学分"><el-input-number v-model="form.credit" :min="0" :max="10" :step="0.5" /></el-form-item>
        <el-form-item label="任课教师">
          <el-select v-model="form.teacherId" style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="`${t.full_name}(${t.username})`" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学期"><el-input v-model="form.term" placeholder="如 2025-2026-2" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="OPEN" value="OPEN" />
            <el-option label="CLOSED" value="CLOSED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'

const rows = ref([])
const teachers = ref([])
const visible = ref(false)
const editingId = ref(0)
const form = reactive({ courseNo: '', courseName: '', credit: 3, teacherId: null, term: '2025-2026-2', status: 'OPEN' })

const load = async () => {
  const [c, u] = await Promise.all([http.get('/admin/courses'), http.get('/admin/users')])
  rows.value = c.data
  teachers.value = u.data.filter((x) => x.role_code === 'teacher')
}

const openCreate = () => {
  editingId.value = 0
  Object.assign(form, { courseNo: '', courseName: '', credit: 3, teacherId: teachers.value[0]?.id || null, term: '2025-2026-2', status: 'OPEN' })
  visible.value = true
}

const openEdit = (row) => {
  editingId.value = row.id
  const teacher = teachers.value.find((x) => x.full_name === row.teacher_name)
  Object.assign(form, {
    courseNo: row.course_no,
    courseName: row.course_name,
    credit: Number(row.credit),
    teacherId: teacher?.id || null,
    term: row.term,
    status: row.status || 'OPEN',
  })
  visible.value = true
}

const submit = async () => {
  if (!form.courseNo || !form.courseName || !form.teacherId) {
    ElMessage.warning('请补全课程信息')
    return
  }
  if (editingId.value) {
    await http.put(`/admin/courses/${editingId.value}`, form)
  } else {
    await http.post('/admin/courses', form)
  }
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

load()
</script>

<style scoped>
.top-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
</style>
