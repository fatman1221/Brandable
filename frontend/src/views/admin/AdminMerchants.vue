<template>
  <div class="panel-card">
    <div class="top-row">
      <h2 class="page-title">商户管理</h2>
      <el-button type="primary" @click="openCreate">新增商户</el-button>
    </div>

    <el-table :data="rows" stripe>
      <el-table-column prop="name" label="商户" min-width="180" />
      <el-table-column prop="type_name" label="分类" width="110" />
      <el-table-column prop="phone" label="电话" width="140" />
      <el-table-column prop="address" label="地址" min-width="220" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column label="操作" width="90">
        <template #default="{ row }"><el-button type="primary" link @click="openEdit(row)">编辑</el-button></template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" :title="editingId ? '编辑商户' : '新增商户'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="分类ID"><el-input-number v-model="form.typeId" :min="1" :max="20" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="营业时间"><el-input v-model="form.businessHours" placeholder="09:00-21:00" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="UP" value="UP" />
            <el-option label="DOWN" value="DOWN" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortNo" :min="0" :max="999" /></el-form-item>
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
const form = reactive({ name: '', typeId: 1, phone: '', address: '', businessHours: '', status: 'UP', sortNo: 0 })

const load = async () => {
  const res = await http.get('/admin/merchants')
  rows.value = res.data
}

const openCreate = () => {
  editingId.value = 0
  Object.assign(form, { name: '', typeId: 1, phone: '', address: '', businessHours: '', status: 'UP', sortNo: 0 })
  visible.value = true
}

const openEdit = (row) => {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    typeId: row.type_id || 1,
    phone: row.phone,
    address: row.address,
    businessHours: row.business_hours || '',
    status: row.status,
    sortNo: row.sort_no || 0,
  })
  visible.value = true
}

const submit = async () => {
  if (!form.name) {
    ElMessage.warning('商户名称不能为空')
    return
  }
  if (editingId.value) {
    await http.put(`/admin/merchants/${editingId.value}`, form)
  } else {
    await http.post('/admin/merchants', form)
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
