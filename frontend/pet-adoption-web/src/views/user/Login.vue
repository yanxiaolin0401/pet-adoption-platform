<!--
  登录页面组件
  支持用户和管理员登录

  @author sunhui
  @since 1.0.0
-->
<template>
  <div class="login-page">
    <div class="login-card">
      <h1 class="login-title">🐾 {{ activeRole === 'admin' ? '管理员登录' : '用户登录' }}</h1>

      <el-radio-group v-model="activeRole" size="large" class="role-switch">
        <el-radio-button label="user">用户登录</el-radio-button>
        <el-radio-button label="admin">管理员登录</el-radio-button>
      </el-radio-group>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="80px"
        @submit.prevent="handleLogin"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="formData.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="formData.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            style="width: 100%"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : (activeRole === 'admin' ? '管理员登录' : '用户登录') }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <span>还没有账号？</span>
        <router-link to="/register">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { auth } from '@/utils/auth'
import * as authApi from '@/api/auth'

const router = useRouter()
const route = useRoute()

const formRef = ref()
const loading = ref(false)
const activeRole = ref('user')

const formData = ref({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  try {
    await formRef.value.validate()
    loading.value = true

    const result = await authApi.login(formData.value)
    const expectedRole = activeRole.value === 'admin' ? 'ADMIN' : 'USER'

    if (result.role !== expectedRole) {
      const roleText = activeRole.value === 'admin' ? '管理员' : '普通用户'
      ElMessage.error(`该账号不是${roleText}身份，请切换登录类型`)
      return
    }

    // 保存Token和用户信息
    auth.setToken(result.token)
    auth.setUser({
      id: result.userId,
      username: result.username,
      nickname: result.nickname,
      avatarUrl: result.avatarUrl,
      role: result.role
    })

    ElMessage.success('登录成功')

    // 跳转到重定向地址或首页
    const redirect = route.query.redirect || '/home'
    router.push(redirect)
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (route.query.role === 'admin') {
    activeRole.value = 'admin'
  }
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-lg);
  padding-top: 70px;
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: #FFFFFF;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  padding: var(--space-2xl);
}

.login-title {
  text-align: center;
  color: var(--primary-color);
  margin-bottom: var(--space-2xl);
  font-size: 28px;
}

.role-switch {
  display: flex;
  justify-content: center;
  margin-bottom: var(--space-lg);
}

.login-footer {
  text-align: center;
  margin-top: var(--space-lg);
  color: var(--text-secondary);
}

.login-footer a {
  color: var(--primary-color);
  margin-left: var(--space-sm);
  font-weight: 500;
}

.login-footer a:hover {
  color: var(--primary-dark);
}
</style>
