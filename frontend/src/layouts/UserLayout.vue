<template>
  <div class="layout">
    <aside class="sidebar">
      <router-link class="brand" to="/">
        <span class="brand-mark"><el-icon><Search /></el-icon></span>
        <span class="brand-text">
          <strong>校园失物招领</strong>
          <span>Campus Lost &amp; Found</span>
        </span>
      </router-link>

      <div>
        <div class="nav-group-title">主导航</div>
        <nav class="nav">
          <router-link to="/" :class="{ active: $route.path === '/' }">
            <el-icon><House /></el-icon><span>工作台</span>
          </router-link>
          <router-link to="/items" :class="{ active: $route.path.startsWith('/items') }">
            <el-icon><Box /></el-icon><span>失物招领</span>
          </router-link>
          <router-link to="/matches" :class="{ active: $route.path === '/matches' }">
            <el-icon><MagicStick /></el-icon><span>智能配对</span>
          </router-link>
          <router-link to="/heatmap" :class="{ active: $route.path === '/heatmap' }">
            <el-icon><DataAnalysis /></el-icon><span>失物热力</span>
          </router-link>
          <router-link to="/map" :class="{ active: $route.path === '/map' }">
            <el-icon><MapLocation /></el-icon><span>校园地图</span>
          </router-link>
          <router-link to="/about" :class="{ active: $route.path === '/about' }">
            <el-icon><InfoFilled /></el-icon><span>项目说明</span>
          </router-link>
        </nav>
      </div>

      <div class="sidebar-footer">
        <div class="side-user" v-if="authState.user">
          <div class="side-user-info">
            <span class="avatar">{{ initial }}</span>
            <div>
              <strong>{{ authState.user.displayName || authState.user.username }}</strong>
              <span>{{ authState.user.roleLabel || authState.user.role }}</span>
            </div>
          </div>
          <div class="side-user-actions">
            <router-link v-if="isAdmin" to="/admin">
              <el-icon><Setting /></el-icon>管理后台
            </router-link>
            <button class="logout-btn" type="button" @click="logout">退出登录</button>
          </div>
        </div>
        <div>
          <strong>校园失物招领平台 v1.6</strong><br />
          Vue 3 · Element Plus · Spring Boot 4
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
import { authState, clearAuth, isAdmin } from '../stores/auth'

const router = useRouter()
const initial = computed(() => {
  const name = authState.user?.displayName || authState.user?.username || '?'
  return name.slice(0, 1).toUpperCase()
})

function logout() {
  clearAuth()
  router.push('/login')
}
</script>
