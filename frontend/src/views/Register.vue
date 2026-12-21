<template>
  <div class="auth-page">
    <div class="auth-card wide">
      <div class="auth-brand">
        <span class="auth-logo"><el-icon><Search /></el-icon></span>
        <div>
          <strong>校园失物招领</strong>
          <span>用户端 · 注册账号</span>
        </div>
      </div>

      <h1>创建账号</h1>
      <p class="auth-sub">注册后使用账号与密码进入用户端，安全问题用于找回密码</p>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="3-20 位字母、数字或下划线" maxlength="20" />
          </el-form-item>
          <el-form-item label="显示名称" prop="displayName">
            <el-input v-model="form.displayName" placeholder="例如：林晓（留空则使用用户名）" maxlength="30" />
          </el-form-item>
        </div>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="用于找回密码，例如 student@example.com" maxlength="100" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="6-50 位" maxlength="50" />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入密码" maxlength="50" />
          </el-form-item>
        </div>
        <el-form-item label="找回密码的安全问题" prop="securityQuestion">
          <el-select v-model="form.securityQuestion" placeholder="请选择安全问题" style="width: 100%">
            <el-option label="我的第一所学校是？" value="我的第一所学校是？" />
            <el-option label="我最喜欢的颜色是？" value="我最喜欢的颜色是？" />
            <el-option label="我养过的第一只宠物叫什么？" value="我养过的第一只宠物叫什么？" />
            <el-option label="我的母亲姓名是？" value="我的母亲姓名是？" />
          </el-select>
        </el-form-item>
        <el-form-item label="安全问题答案" prop="securityAnswer">
          <el-input v-model="form.securityAnswer" placeholder="请牢记答案，找回密码时需要验证" maxlength="60" />
          <div class="auth-sub" style="margin: 4px 0 0">答案不区分大小写，忽略空格</div>
        </el-form-item>
        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="submit">
          注册账号
        </el-button>
      </el-form>

      <div class="auth-links">
        <router-link to="/login">已有账号？返回登录</router-link>
        <router-link to="/admin/login">管理员入口 →</router-link>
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
const form = reactive({
  username: '', displayName: '', email: '', password: '', confirmPassword: '',
  securityQuestion: '', securityAnswer: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_]{3,20}$/, message: '用户名需为 3-20 位字母、数字或下划线', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 50, message: '密码长度需为 6-50 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: (rule, value, cb) => value === form.password ? cb() : cb(new Error('两次输入的密码不一致')), trigger: 'blur' }
  ],
  securityQuestion: [{ required: true, message: '请选择安全问题', trigger: 'change' }],
  securityAnswer: [{ required: true, message: '请输入安全问题答案', trigger: 'blur' }]
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await authApi.register(form)
    ElMessage.success('注册成功，请使用新账号登录')
    router.push('/login')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>
