<template>
  <div class="login-page">
    <div class="login-wrapper">
      <div class="login-brand">
        <div class="brand-badge">
          <el-icon :size="28"><Reading /></el-icon>
        </div>
        <h1>图书管理系统</h1>
        <p class="brand-desc">简洁高效的图书馆信息化管理平台</p>
        <ul class="feature-list">
          <li>
            <el-icon><CircleCheck /></el-icon>
            <span>图书信息统一管理，快速检索与分类筛选</span>
          </li>
          <li>
            <el-icon><CircleCheck /></el-icon>
            <span>读者档案集中维护，信息清晰易查</span>
          </li>
          <li>
            <el-icon><CircleCheck /></el-icon>
            <span>借阅归还全流程记录，库存实时同步</span>
          </li>
        </ul>
      </div>

      <div class="login-panel">
        <div class="login-header">
          <h2>欢迎登录</h2>
          <p>请输入账号和密码进入系统</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" @keyup.enter="handleLogin">
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              autocomplete="username"
              autofocus
              clearable
            />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              autocomplete="current-password"
              show-password
            />
          </el-form-item>
          <el-button type="primary" class="login-button" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form>

        <div class="demo-accounts">
          <span class="demo-label">测试账号：</span>
          <el-button link type="primary" @click="fillAccount('admin', 'admin123')">
            管理员 admin / admin123
          </el-button>
          <el-button link type="info" @click="fillAccount('user', 'user123')">
            普通用户 user / user123
          </el-button>
        </div>
      </div>
    </div>
    <div class="login-footer">大学课程设计 · Vue 3 + Spring Boot 图书管理系统</div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheck, Lock, Reading, User } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, whitespace: true, message: '请输入用户名', trigger: 'blur' },
    { max: 50, message: '用户名不能超过50个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { max: 100, message: '密码不能超过100个字符', trigger: 'blur' }
  ]
}

function fillAccount(username, password) {
  form.username = username
  form.password = password
  formRef.value?.clearValidate()
}

async function handleLogin() {
  if (loading.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  loading.value = true
  try {
    await authStore.login({
      username: form.username.trim(),
      password: form.password
    })
    ElMessage.success('登录成功')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
    const target = redirect.startsWith('/') && !redirect.startsWith('//') && !redirect.startsWith('/login')
      ? redirect
      : '/dashboard'
    await router.replace(target)
  } catch {
    // 错误提示已由 Axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  padding: 32px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 48%, #f8fafc 100%);
}

.login-wrapper {
  width: min(960px, 94vw);
  display: flex;
  overflow: hidden;
  border-radius: 20px;
  background-color: #fff;
  box-shadow: 0 24px 60px rgba(30, 64, 175, 0.16);
}

.login-brand {
  width: 45%;
  padding: 46px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  color: #fff;
  background: linear-gradient(160deg, #1e3a8a 0%, #2563eb 100%);
}

.brand-badge {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: rgba(255, 255, 255, 0.16);
}

.login-brand h1 {
  margin: 20px 0 8px;
  font-size: 28px;
  font-weight: 600;
  letter-spacing: 1px;
}

.brand-desc {
  margin: 0 0 30px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.78);
}

.feature-list {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feature-list li {
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: 13px;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.88);
}

.feature-list .el-icon {
  flex-shrink: 0;
  font-size: 16px;
  color: #bfdbfe;
}

.login-panel {
  flex: 1;
  padding: 46px 44px 40px;
}

.login-header {
  margin-bottom: 24px;
}

.login-header h2 {
  margin: 0 0 8px;
  font-size: 24px;
  font-weight: 600;
  color: #111827;
}

.login-header p {
  margin: 0;
  font-size: 13px;
  color: #6b7280;
}

.login-button {
  width: 100%;
  height: 44px;
  margin-top: 6px;
  font-size: 15px;
  font-weight: 500;
  letter-spacing: 2px;
}

.demo-accounts {
  margin-top: 22px;
  padding-top: 16px;
  border-top: 1px dashed #e5e7eb;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 2px;
  font-size: 12px;
}

.demo-label {
  color: #9ca3af;
}

.login-footer {
  margin-top: 20px;
  font-size: 12px;
  color: #9ca3af;
}

@media (max-width: 820px) {
  .login-brand {
    display: none;
  }

  .login-wrapper {
    width: min(440px, 94vw);
  }

  .login-panel {
    padding: 34px 26px 30px;
  }
}
</style>
