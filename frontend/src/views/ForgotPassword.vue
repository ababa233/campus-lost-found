<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-brand">
        <span class="auth-logo"><el-icon><Search /></el-icon></span>
        <div>
          <strong>校园失物招领</strong>
          <span>用户端 · 找回密码</span>
        </div>
      </div>

      <h1>找回密码</h1>
      <p class="auth-sub">填写注册时的账号、安全问题答案，并设置新密码</p>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="账号或邮箱" prop="identifier">
          <el-input v-model="form.identifier" placeholder="请输入注册时的用户名或邮箱" maxlength="100" />
        </el-form-item>
        <el-form-item label="安全问题答案" prop="securityAnswer">
          <el-input v-model="form.securityAnswer" placeholder="请输入注册时设置的安全问题答案" maxlength="60" />
          <div class="auth-sub" style="margin: 4px 0 0">答案不区分大小写，忽略空格</div>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password placeholder="6-50 位" maxlength="50" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入新密码" maxlength="50" />
        </el-form-item>
        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="submit">
          重置密码
        </el-button>
      </el-form>

      <div class="auth-links">
        <router-link to="/login">想起密码了？返回登录</router-link>
        <router-link to="/register">注册新账号</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ identifier: '', securityAnswer: '', newPassword: '', confirmPassword: '' })
const rules = {
  identifier: [{ required: true, message: '请输入账号或邮箱', trigger: 'blur' }],
  securityAnswer: [{ required: true, message: '请输入安全问题答案', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 50, message: '新密码长度需为 6-50 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: (rule, value, cb) => value === form.newPassword ? cb() : cb(new Error('两次输入的新密码不一致')), trigger: 'blur' }
  ]
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await authApi.forgotPassword(form)
    ElMessage.success('密码已重置，请使用新密码登录')
    router.push('/login')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>
