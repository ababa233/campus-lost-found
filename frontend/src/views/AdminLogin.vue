<template>
  <div class="auth-page admin-auth-page">
    <div class="auth-card">
      <div class="auth-brand">
        <span class="auth-logo admin-auth-logo"><el-icon><Lock /></el-icon></span>
        <div>
          <strong>校园失物招领</strong>
          <span>管理后台 · Admin Console</span>
        </div>
      </div>

      <h1>管理员登录</h1>
      <p class="auth-sub">管理后台仅允许管理员账号进入，可管理用户、失物信息与分类</p>

      <el-form :model="form" label-position="top" @submit.prevent="submit">
        <el-form-item label="管理员账号">
          <el-input v-model="form.username" placeholder="请输入管理员账号" size="large" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large" autocomplete="current-password" @keyup.enter="submit" />
        </el-form-item>
        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="submit">
          进入管理后台
        </el-button>
      </el-form>

      <div class="auth-switch">
        <router-link to="/login">← 返回用户端登录</router-link>
        <span class="dot">·</span>
        <router-link to="/register">注册普通用户</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import { clearAuth, setAuth } from '../stores/auth'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入管理员账号和密码')
    return
  }
  loading.value = true
  try {
    const data = await authApi.login({ username: form.username.trim(), password: form.password })
    if (data.user.role !== 'ADMIN') {
      clearAuth()
      ElMessage.error('该账号不是管理员，无法进入管理后台')
      return
    }
    setAuth(data.token, data.user)
    ElMessage.success('管理员登录成功')
    router.push('/admin')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>
