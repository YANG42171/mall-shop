<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h2 class="title">数码电商商城 · 登录</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-button type="primary" class="submit" :loading="loading" @click="handleLogin">登 录</el-button>
        <div class="links">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
          <router-link to="/home" class="guest">游客浏览</router-link>
        </div>
        <el-alert
          class="tip"
          title="测试账号：admin / 123456（管理员），user / 123456（普通用户）"
          type="info"
          :closable="false"
        />
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const store = useStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', password: '' })

// 自定义校验：用户名不能包含空格
const validateUsername = (rule, value, callback) => {
  if (!value) return callback(new Error('请输入用户名'))
  if (/\s/.test(value)) return callback(new Error('用户名不能包含空格'))
  if (value.length < 3) return callback(new Error('用户名至少3位'))
  callback()
}
const validatePassword = (rule, value, callback) => {
  if (!value) return callback(new Error('请输入密码'))
  if (value.length < 6) return callback(new Error('密码至少6位'))
  callback()
}

const rules = {
  username: [{ validator: validateUsername, trigger: 'blur' }],
  password: [{ validator: validatePassword, trigger: 'blur' }]
}

const handleLogin = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await store.dispatch('user/login', form)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect
    router.replace(redirect && typeof redirect === 'string' ? redirect : '/home')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
}
.auth-card { width: 420px; border-radius: 14px; padding: 18px 14px; }
.title { text-align: center; margin-bottom: 26px; color: #303133; }
.submit { width: 100%; margin-top: 6px; }
.links { margin-top: 14px; font-size: 13px; color: #606266; display: flex; gap: 8px; align-items: center; }
.links a { color: #409eff; }
.links .guest { margin-left: auto; }
.tip { margin-top: 16px; }
</style>
