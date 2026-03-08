<template>
  <div class="panel-card">
    <div class="head-row">
      <h2 class="page-title">成绩管理</h2>
      <div class="head-tools">
        <el-tag type="success" effect="plain">已录入 {{ completedCount }}/{{ filteredRows.length }}</el-tag>
      </div>
    </div>

    <div class="toolbar">
      <el-select v-model="term" style="width: 220px" placeholder="先选学期" @change="onTermChange">
        <el-option v-for="t in terms" :key="t" :label="t" :value="t" />
      </el-select>
      <el-select v-model="courseId" style="width: 280px" placeholder="再选课程" :disabled="!term" @change="loadStudents">
        <el-option v-for="c in courses" :key="c.id" :label="`${c.course_name} (${c.term})`" :value="c.id" />
      </el-select>
      <el-input v-model="keyword" style="width: 220px" clearable placeholder="筛选学生姓名/学号" />
      <el-button type="primary" plain :disabled="!term || !courseId" @click="loadStudents">刷新</el-button>
    </div>

    <el-empty v-if="!term" description="请先选择学期" />
    <template v-else>
      <el-table :data="filteredRows" stripe>
        <el-table-column prop="student_no" label="学号" width="140" />
        <el-table-column prop="full_name" label="姓名" width="140" />
        <el-table-column label="成绩" width="170">
          <template #default="{ row }">
            <el-input-number
              v-model="row.scoreEdit"
              :min="0"
              :max="100"
              :step="1"
              controls-position="right"
              @change="markDirty(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="绩点" width="170">
          <template #default="{ row }">
            <el-input-number
              v-model="row.gpaEdit"
              :min="0"
              :max="5"
              :step="0.1"
              :precision="1"
              controls-position="right"
              @change="markDirty(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="term" label="学期" min-width="140" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link :disabled="!row.dirty" @click="saveRow(row)">保存</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="footer-actions">
        <el-button type="primary" :loading="batchSaving" :disabled="!courseId" @click="saveAll">保存全部修改</el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'

const terms = ref([])
const term = ref('')
const courses = ref([])
const rows = ref([])
const courseId = ref()
const keyword = ref('')
const batchSaving = ref(false)

const filteredRows = computed(() => {
  const k = keyword.value.trim().toLowerCase()
  if (!k) return rows.value
  return rows.value.filter((r) =>
    String(r.student_no).toLowerCase().includes(k) || String(r.full_name).toLowerCase().includes(k)
  )
})

const completedCount = computed(() => filteredRows.value.filter((r) => r.scoreEdit !== null && r.gpaEdit !== null).length)

const markDirty = (row) => {
  row.dirty = row.scoreEdit !== row.score || row.gpaEdit !== row.gpa
}

const loadTerms = async () => {
  const res = await http.get('/meta/terms')
  terms.value = res.data
}

const onTermChange = async () => {
  courseId.value = undefined
  rows.value = []
  if (!term.value) {
    courses.value = []
    return
  }
  const res = await http.get('/teacher/courses', { params: { term: term.value } })
  courses.value = res.data
}

const loadStudents = async () => {
  if (!courseId.value) {
    rows.value = []
    return
  }
  const res = await http.get('/teacher/course-students', { params: { courseId: courseId.value, term: term.value } })
  rows.value = res.data.map((r) => ({
    ...r,
    scoreEdit: r.score ?? null,
    gpaEdit: r.gpa ?? null,
    dirty: false,
  }))
}

const validateRow = (row) => {
  if (row.scoreEdit === null || row.gpaEdit === null) {
    return '成绩和绩点不能为空'
  }
  if (row.scoreEdit < 0 || row.scoreEdit > 100) {
    return '成绩必须在 0~100'
  }
  if (row.gpaEdit < 0 || row.gpaEdit > 5) {
    return '绩点必须在 0~5'
  }
  return ''
}

const saveRow = async (row) => {
  const err = validateRow(row)
  if (err) {
    ElMessage.warning(`${row.full_name}：${err}`)
    return
  }
  await http.post('/teacher/grades', {
    studentId: row.student_id,
    courseId: courseId.value,
    term: row.term,
    score: row.scoreEdit,
    gpa: row.gpaEdit,
  })
  row.score = row.scoreEdit
  row.gpa = row.gpaEdit
  row.dirty = false
  ElMessage.success(`${row.full_name} 保存成功`)
}

const saveAll = async () => {
  const changed = rows.value.filter((r) => r.dirty)
  if (!changed.length) {
    ElMessage.info('没有待保存的修改')
    return
  }
  batchSaving.value = true
  try {
    for (const row of changed) {
      const err = validateRow(row)
      if (err) {
        ElMessage.warning(`${row.full_name}：${err}`)
        continue
      }
      await http.post('/teacher/grades', {
        studentId: row.student_id,
        courseId: courseId.value,
        term: row.term,
        score: row.scoreEdit,
        gpa: row.gpaEdit,
      })
      row.score = row.scoreEdit
      row.gpa = row.gpaEdit
      row.dirty = false
    }
    ElMessage.success('批量保存完成')
  } finally {
    batchSaving.value = false
  }
}

loadTerms()
</script>

<style scoped>
.head-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.toolbar {
  margin-bottom: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.footer-actions {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}
</style>
