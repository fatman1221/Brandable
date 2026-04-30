<template>
  <div class="register-wrap">
    <div class="register-card panel-card">
      <h1>用户注册</h1>
      <p class="sub">支持学生与教师注册（管理员仅可后台添加）</p>
      <el-form :model="form" @submit.prevent="submit">
        <el-form-item label="账号" label-width="70px"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="密码" label-width="70px"><el-input v-model="form.password" type="password" show-password /></el-form-item>
        <el-form-item label="姓名" label-width="70px"><el-input v-model="form.fullName" /></el-form-item>
        <el-form-item label="身份" label-width="70px">
          <el-radio-group v-model="form.role">
            <el-radio-button label="student">学生</el-radio-button>
            <el-radio-button label="teacher">教师</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="院系" label-width="70px"><el-input v-model="form.department" /></el-form-item>
        <el-form-item v-if="form.role === 'student'" label="班级" label-width="70px"><el-input v-model="form.className" /></el-form-item>
        <el-form-item v-if="form.role === 'student'" label="学号" label-width="70px"><el-input v-model="form.studentNo" /></el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="submit">注册</el-button>
          <router-link to="/login" class="login-link">已有账号，去登录</router-link>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import http from '../../api/http'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  fullName: '',
  role: 'student',
  department: '',
  className: '',
  studentNo: '',
})

const submit = async () => {
  if (!form.username || !form.password || !form.fullName || !form.department) {
    ElMessage.warning('请填写完整注册信息')
    return
  }
  if (form.role === 'student' && (!form.className || !form.studentNo)) {
    ElMessage.warning('请填写完整注册信息')
    return
  }
  loading.value = true
  try {
    const res = await http.post('/auth/register', form)
    ElMessage.success(res.data.message || '注册成功')
    router.push('/login')
  } catch (e) {
    ElMessage.error(String(e))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-wrap {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 14px;
  background: linear-gradient(180deg, #f0fdfa 0%, #f8fafc 55%);
}

.register-card {
  width: min(560px, 100%);
}

h1 {
  margin: 0 0 8px;
}

.sub {
  margin: 0 0 16px;
  color: var(--text-sub);
}

.login-link {
  margin-left: 12px;
  color: #0f766e;
  text-decoration: none;
}
</style>
