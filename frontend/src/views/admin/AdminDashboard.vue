<template>
  <div>
    <div class="page-head">
      <div>
        <h1>管理控制台</h1>
        <p>用户、失物信息与分类的统一管理 · 当前管理员 {{ authState.user?.username }}</p>
      </div>
      <div class="page-actions">
        <el-button @click="$router.push('/admin/items')">信息管理</el-button>
        <el-button type="primary" @click="$router.push('/admin/users')">用户管理</el-button>
      </div>
    </div>

    <section class="stat-grid">
      <article class="stat-card">
        <div class="stat-top"><span class="stat-label">注册用户</span><span class="stat-icon" style="--tone:#6366f1"><el-icon><User /></el-icon></span></div>
        <div class="stat-value">{{ data.userCount }}</div>
        <div class="stat-foot">可用账号 {{ data.enabledCount }} 个 · 管理员 {{ data.adminCount }} 个</div>
      </article>
      <article class="stat-card">
        <div class="stat-top"><span class="stat-label">信息总数</span><span class="stat-icon" style="--tone:#2563eb"><el-icon><Box /></el-icon></span></div>
        <div class="stat-value">{{ data.stats.total }}</div>
        <div class="stat-foot">寻物 {{ data.stats.lostCount }} · 招领 {{ data.stats.foundCount }}</div>
      </article>
      <article class="stat-card">
        <div class="stat-top"><span class="stat-label">待认领</span><span class="stat-icon" style="--tone:#f59e0b"><el-icon><Clock /></el-icon></span></div>
        <div class="stat-value">{{ data.stats.open }}</div>
        <div class="stat-foot">认领中 {{ data.stats.claimed }} · 已归还 {{ data.stats.returned }}</div>
      </article>
      <article class="stat-card">
        <div class="stat-top"><span class="stat-label">物品分类</span><span class="stat-icon" style="--tone:#10b981"><el-icon><PriceTag /></el-icon></span></div>
        <div class="stat-value">{{ data.categoryCount }}</div>
        <div class="stat-foot">近 7 天新增 {{ data.stats.recentWeek }} 条</div>
      </article>
    </section>

    <section class="dash-grid">
      <div class="card">
        <div class="card-head"><h2><el-icon><Clock /></el-icon>最新失物招领信息</h2><el-button link type="primary" @click="$router.push('/admin/items')">全部 →</el-button></div>
        <div class="card-body">
          <el-table :data="data.latestItems" style="width: 100%">
            <el-table-column label="物品" min-width="200">
              <template #default="{ row }">
                <router-link :to="`/items/${row.id}`">{{ row.title }}</router-link>
              </template>
            </el-table-column>
            <el-table-column prop="typeLabel" label="类型" width="100" />
            <el-table-column prop="statusLabel" label="状态" width="90" />
            <el-table-column prop="location" label="地点" min-width="140" />
          </el-table>
        </div>
      </div>
      <div class="card">
        <div class="card-head"><h2><el-icon><User /></el-icon>最新注册用户</h2><el-button link type="primary" @click="$router.push('/admin/users')">全部 →</el-button></div>
        <div class="card-body">
          <div v-for="u in data.latestUsers" :key="u.id" class="match-item">
            <span class="cell-thumb avatar-square">{{ (u.displayName || u.username || '?').slice(0, 1) }}</span>
            <div class="match-info">
              <strong>{{ u.displayName || u.username }}</strong>
              <div class="meta-row">{{ u.username }} · {{ u.roleLabel }}</div>
            </div>
            <span class="badge" :class="u.enabled ? 'status-returned' : 'status-open'">{{ u.enabled ? '启用' : '停用' }}</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '../../api'
import { authState } from '../../stores/auth'

const data = reactive({
  stats: { total: 0, lostCount: 0, foundCount: 0, open: 0, claimed: 0, returned: 0, recentWeek: 0 },
  userCount: 0, adminCount: 0, enabledCount: 0, categoryCount: 0, latestItems: [], latestUsers: []
})

onMounted(async () => {
  try {
    Object.assign(data, await adminApi.dashboard())
  } catch (e) {
    ElMessage.error(e.message)
  }
})
</script>
