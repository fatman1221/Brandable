<template>
  <div class="login-wrap" :style="{ backgroundImage: `linear-gradient(110deg, rgba(8,47,73,.35), rgba(15,118,110,.55)), url(${loginBg})` }">
    <div class="login-card">
      <div class="left">
        <h1 class="title">工大青年街综合服务平台</h1>
        <p class="sub">统一认证入口，按角色自动进入学生端 / 教师端 / 商家端 / 管理后台</p>
        <ul class="feature">
          <li>教务查询与成绩管理</li>
          <li>青年街商户与服务信息</li>
          <li>论坛与通知统一入口</li>
        </ul>
      </div>
      <div class="right panel-card">
        <div class="mode-switch">
          <button :class="{ active: mode === 'login' }" @click="switchMode('login')">登录</button>
          <button :class="{ active: mode === 'register' }" @click="switchMode('register')">注册</button>
        </div>

        <h2 class="form-title">{{ mode === "login" ? "账号登录" : "账号注册" }}</h2>

        <el-form v-if="mode === 'login'" :model="loginForm" @submit.prevent="onLogin">
          <el-form-item>
            <el-input v-model="loginForm.username" placeholder="账号：student01 / teacher01 / merchant01 / admin01" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="loginForm.password" show-password placeholder="密码：123456" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="btn" @click="onLogin">登录系统</el-button>
          </el-form-item>
        </el-form>

        <el-form v-else :model="registerForm" @submit.prevent="onRegister">
          <el-form-item>
            <el-input v-model="registerForm.username" placeholder="请输入账号" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="registerForm.password" show-password placeholder="请输入密码" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="registerForm.fullName" placeholder="请输入姓名" />
          </el-form-item>
          <el-form-item>
            <el-radio-group v-model="registerForm.role">
              <el-radio-button label="student">学生</el-radio-button>
              <el-radio-button label="admin">管理员</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item>
            <el-input v-model="registerForm.department" placeholder="请输入院系" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="btn" @click="onRegister">提交注册</el-button>
          </el-form-item>
        </el-form>

        <div class="links">
          <router-link to="/">首页</router-link>
          <router-link to="/forum">论坛</router-link>
          <a href="javascript:void(0)" @click="switchMode(mode === 'login' ? 'register' : 'login')">
            {{ mode === "login" ? "去注册" : "去登录" }}
          </a>
        </div>
        <p class="hint">MySQL: 127.0.0.1:3306 / brandable</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import http from '../../api/http'
import loginBg from '../../assets/login-bg.svg'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const loading = ref(false)
const mode = ref(route.path === '/register' ? 'register' : 'login')
const loginForm = reactive({ username: 'admin01', password: '123456' })
const registerForm = reactive({
  username: '',
  password: '',
  fullName: '',
  role: 'student',
  department: '',
})

const roleHomePath = (role) => {
  if (role === 'merchant') return '/merchant-center'
  return `/${role || 'student'}`
}

const switchMode = (nextMode) => {
  mode.value = nextMode
  router.replace(nextMode === 'register' ? '/register' : '/login')
}

watch(
  () => route.path,
  (p) => {
    mode.value = p === '/register' ? 'register' : 'login'
  }
)

const onLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const data = await auth.login(loginForm)
    router.push(roleHomePath(data.role))
  } catch (err) {
    ElMessage.error(String(err))
  } finally {
    loading.value = false
  }
}

const onRegister = async () => {
  if (!registerForm.username || !registerForm.password || !registerForm.fullName) {
    ElMessage.warning('请填写完整注册信息')
    return
  }
  loading.value = true
  try {
    const res = await http.post('/auth/register', registerForm)
    ElMessage.success(res.data.message || '注册成功')
    loginForm.username = registerForm.username
    loginForm.password = registerForm.password
    mode.value = 'login'
    router.replace('/login')
  } catch (err) {
    ElMessage.error(String(err))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  min-height: 100vh;
  padding: 28px;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-card {
  width: min(1080px, 100%);
  display: grid;
  grid-template-columns: 1.2fr 0.9fr;
  gap: 20px;
  align-items: stretch;
}

.left {
  padding: 48px 34px;
  border: 1px solid rgba(255, 255, 255, 0.24);
  border-radius: 18px;
  background: rgba(15, 23, 42, 0.22);
  backdrop-filter: blur(2px);
}

.title {
  margin: 0 0 14px;
  font-size: 34px;
  color: #ffffff;
  line-height: 1.2;
}

.sub {
  margin: 0;
  color: rgba(255, 255, 255, 0.88);
  font-size: 15px;
  max-width: 520px;
}

.feature {
  margin: 28px 0 0;
  padding-left: 18px;
  color: rgba(255, 255, 255, 0.92);
  line-height: 1.9;
}

.right {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 28px;
}

.mode-switch {
  display: grid;
  grid-template-columns: 1fr 1fr;
  border: 1px solid #d8e6e1;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 14px;
}

.mode-switch button {
  border: 0;
  background: #f8fbfa;
  color: #51616e;
  height: 36px;
  cursor: pointer;
  font-weight: 600;
}

.mode-switch button.active {
  background: #0f766e;
  color: #fff;
}

.form-title {
  margin: 0 0 16px;
  font-size: 22px;
}

.btn {
  width: 100%;
  height: 40px;
  font-weight: 600;
}

.hint {
  margin: 6px 0 0;
  color: var(--text-sub);
  font-size: 12px;
}

.links {
  display: flex;
  gap: 12px;
  margin-top: 2px;
}

.links a {
  color: #0f766e;
  text-decoration: none;
  font-size: 13px;
}

@media (max-width: 900px) {
  .login-wrap {
    padding: 14px;
  }

  .login-card {
    grid-template-columns: 1fr;
  }

  .left {
    padding: 28px 20px;
  }

  .title {
    font-size: 28px;
  }
}
</style>
