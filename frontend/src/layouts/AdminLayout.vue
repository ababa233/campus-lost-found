<template>
  <div class="layout">
    <aside class="sidebar admin-sidebar">
      <router-link class="brand" to="/admin">
        <span class="brand-mark"><el-icon><Lock /></el-icon></span>
        <span class="brand-text">
          <strong>管理后台</strong>
          <span>Campus Lost &amp; Found</span>
        </span>
      </router-link>

      <div>
        <div class="nav-group-title">管理导航</div>
        <nav class="nav">
          <router-link to="/admin" :class="{ active: $route.path === '/admin' }">
            <el-icon><Odometer /></el-icon><span>控制台</span>
          </router-link>
          <router-link to="/admin/items" :class="{ active: $route.path === '/admin/items' }">
            <el-icon><Box /></el-icon><span>信息管理</span>
          </router-link>
          <router-link to="/admin/users" :class="{ active: $route.path === '/admin/users' }">
            <el-icon><User /></el-icon><span>用户管理</span>
          </router-link>
          <router-link to="/admin/categories" :class="{ active: $route.path === '/admin/categories' }">
            <el-icon><PriceTag /></el-icon><span>分类管理</span>
          </router-link>
          <router-link to="/">
            <el-icon><Back /></el-icon><span>返回用户端</span>
          </router-link>
        </nav>
      </div>

      <div class="sidebar-footer">
        <div class="side-user" v-if="authState.user">
          <div class="side-user-info">
            <span class="avatar">{{ initial }}</span>
            <div>
              <strong>{{ authState.user.username }}</strong>
              <span>管理员</span>
            </div>
          </div>
          <div class="side-user-actions">
            <button class="logout-btn" type="button" @click="logout">退出管理后台</button>
          </div>
        </div>
        <div>
          <strong>管理后台 · 校园失物招领</strong><br />
          JWT · RBAC · REST API
        </div>
      </div>
    </aside>

    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { authState, clearAuth } from '../stores/auth'

const router = useRouter()
const initial = computed(() => (authState.user?.username || 'A').slice(0, 1).toUpperCase())

function logout() {
  clearAuth()
  router.push('/admin/login')
}
</script>
