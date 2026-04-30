<template>
  <div class="panel-card">
    <div class="top-row">
      <h2 class="page-title">用户管理</h2>
      <el-button type="primary" @click="openCreate">新增用户</el-button>
    </div>

    <el-table :data="rows" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="账号" />
      <el-table-column prop="full_name" label="姓名" />
      <el-table-column prop="role_code" label="角色" />
      <el-table-column prop="department" label="院系/部门" />
      <el-table-column prop="merchant_id" label="商户ID" width="100" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" :title="editingId ? '编辑用户' : '新增用户'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="账号"><el-input v-model="form.username" :disabled="!!editingId" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.fullName" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleCode" style="width: 100%">
            <el-option label="student" value="student" />
            <el-option label="teacher" value="teacher" />
            <el-option label="merchant" value="merchant" />
            <el-option label="admin" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门"><el-input v-model="form.department" /></el-form-item>
        <el-form-item v-if="form.roleCode === 'merchant'" label="商户ID"><el-input-number v-model="form.merchantId" :min="1" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="ENABLED" value="ENABLED" />
            <el-option label="DISABLED" value="DISABLED" />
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
const visible = ref(false)
const editingId = ref(0)
const form = reactive({ username: '', fullName: '', roleCode: 'student', department: '', merchantId: null, status: 'ENABLED' })

const load = async () => {
  const res = await http.get('/admin/users')
  rows.value = res.data
}

const openCreate = () => {
  editingId.value = 0
  Object.assign(form, { username: '', fullName: '', roleCode: 'student', department: '', merchantId: null, status: 'ENABLED' })
  visible.value = true
}

const openEdit = (row) => {
  editingId.value = row.id
  Object.assign(form, {
    username: row.username,
    fullName: row.full_name,
    roleCode: row.role_code,
    department: row.department,
    merchantId: row.merchant_id || null,
    status: row.status,
  })
  visible.value = true
}

const submit = async () => {
  if (!form.username || !form.fullName) {
    ElMessage.warning('账号和姓名不能为空')
    return
  }
  if (editingId.value) {
    await http.put(`/admin/users/${editingId.value}`, form)
  } else {
    await http.post('/admin/users', form)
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
