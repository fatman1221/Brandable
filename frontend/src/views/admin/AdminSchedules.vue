<template>
  <div class="panel-card">
    <h2 class="page-title">排课管理</h2>
    <el-table :data="rows" stripe>
      <el-table-column prop="course_name" label="课程" min-width="180" />
      <el-table-column prop="weekday" label="星期" />
      <el-table-column prop="lesson_slot" label="节次" />
      <el-table-column prop="week_range" label="周次" />
      <el-table-column prop="room_no" label="教室" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }"><el-button type="primary" link @click="openEdit(row)">修改</el-button></template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="visible" title="修改排课" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="教室ID"><el-input-number v-model="form.classroomId" :min="1" /></el-form-item>
        <el-form-item label="星期"><el-input-number v-model="form.weekday" :min="1" :max="7" /></el-form-item>
        <el-form-item label="节次"><el-select v-model="form.lessonSlot"><el-option label="1-2" value="1-2" /><el-option label="3-4" value="3-4" /><el-option label="5-6" value="5-6" /><el-option label="7-8" value="7-8" /></el-select></el-form-item>
        <el-form-item label="周次"><el-input v-model="form.weekRange" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="submit">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'

const rows = ref([])
const visible = ref(false)
const editingId = ref(0)
const form = reactive({ classroomId: 1, weekday: 1, lessonSlot: '1-2', weekRange: '1-16', term: '' })
const load = async () => {
  const res = await http.get('/admin/schedules')
  rows.value = res.data
}
const openEdit = (row) => {
  editingId.value = row.id
  Object.assign(form, { classroomId: row.classroom_id || 1, weekday: row.weekday, lessonSlot: row.lesson_slot, weekRange: row.week_range, term: row.term })
  visible.value = true
}
const submit = async () => {
  await http.put(`/admin/schedules/${editingId.value}`, form)
  visible.value = false
  await load()
  ElMessage.success('已更新')
}
onMounted(async () => {
  await load()
})
</script>
