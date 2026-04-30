<template>
  <div class="register-page">
    <div class="register-card">
      <h1 class="register-title">🐾 {{ activeRole === 'admin' ? '管理员注册' : '用户注册' }}</h1>

      <el-radio-group v-model="activeRole" size="large" class="role-switch">
        <el-radio-button label="user">用户注册</el-radio-button>
        <el-radio-button label="admin">管理员注册</el-radio-button>
      </el-radio-group>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="100px"
        @submit.prevent="handleRegister"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="formData.username"
            placeholder="3-20位字母、数字或下划线"
            prefix-icon="User"
            @keyup.enter="handleRegister"
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="formData.password"
            type="password"
            placeholder="6-20位密码"
            prefix-icon="Lock"
            show-password
            @keyup.enter="handleRegister"
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="formData.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            prefix-icon="Lock"
            show-password
            @keyup.enter="handleRegister"
          />
        </el-form-item>

        <el-form-item label="昵称" prop="nickname">
          <el-input
            v-model="formData.nickname"
            placeholder="请输入昵称"
            prefix-icon="UserFilled"
            @keyup.enter="handleRegister"
          />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input
            v-model="formData.phone"
            placeholder="请输入手机号"
            prefix-icon="Phone"
            @keyup.enter="handleRegister"
          />
        </el-form-item>

        <!-- 管理员注册需要认证密钥 -->
        <el-form-item v-if="activeRole === 'admin'" label="认证密钥" prop="adminKey">
          <el-input
            v-model="formData.adminKey"
            type="password"
            placeholder="请输入管理员认证密钥"
            prefix-icon="Key"
            show-password
            @keyup.enter="handleRegister"
          />
          <div class="key-hint">提示：系统默认管理员认证密钥为 admin2024</div>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            style="width: 100%"
            @click="handleRegister"
          >
            {{ loading ? '注册中...' : '注册' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="register-footer">
        <span>已有账号？</span>
        <router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as authApi from '@/api/auth'

const router = useRouter()
const route = useRoute()

const formRef = ref()
const loading = ref(false)
const activeRole = ref('user')

const formData = ref({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  phone: '',
  adminKey: ''
})

// 管理员认证密钥（系统固定）
const ADMIN_SECRET_KEY = 'admin2024'

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== formData.value.password) {
    callback(new Error('两次密码不一致'))
  } else {
    callback()
  }
}

const validateAdminKey = (rule, value, callback) => {
  if (activeRole.value === 'admin') {
    if (!value) {
      callback(new Error('请输入管理员认证密钥'))
    } else if (value !== ADMIN_SECRET_KEY) {
      callback(new Error('认证密钥错误'))
    } else {
      callback()
    }
  } else {
    callback()
  }
}

const rules = computed(() => ({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20位', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { max: 50, message: '昵称不能超过50个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  adminKey: [
    { validator: validateAdminKey, trigger: 'blur' }
  ]
}))

const handleRegister = async () => {
  try {
    await formRef.value.validate()
    loading.value = true

    const data = {
      username: formData.value.username,
      password: formData.value.password,
      confirmPassword: formData.value.confirmPassword,
      nickname: formData.value.nickname,
      phone: formData.value.phone,
      role: activeRole.value === 'admin' ? 'ADMIN' : 'USER'
    }

    await authApi.register(data)

    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-lg);
  padding-top: 70px;
}

.register-card {
  width: 100%;
  max-width: 450px;
  background: #FFFFFF;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  padding: var(--space-2xl);
}

.register-title {
  text-align: center;
  color: var(--primary-color);
  margin-bottom: var(--space-xl);
  font-size: 28px;
}

.role-switch {
  display: flex;
  justify-content: center;
  margin-bottom: var(--space-lg);
}

.key-hint {
  font-size: 12px;
  color: var(--text-tertiary);
  margin-top: 4px;
}

.register-footer {
  text-align: center;
  margin-top: var(--space-lg);
  color: var(--text-secondary);
}

.register-footer a {
  color: var(--primary-color);
  margin-left: var(--space-sm);
  font-weight: 500;
}

.register-footer a:hover {
  color: var(--primary-dark);
}
</style>
