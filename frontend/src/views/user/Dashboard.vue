<template>
  <div>
    <div class="page-head">
      <div>
        <h1>工作台</h1>
        <p>今日概览 · 校园失物招领信息的整体运行情况</p>
      </div>
      <div class="page-actions">
        <el-button plain @click="$router.push('/items')">浏览全部信息</el-button>
        <el-button type="primary" @click="$router.push('/items/new')">发布信息</el-button>
      </div>
    </div>

    <section class="stat-grid">
      <article class="stat-card">
        <div class="stat-top">
          <span class="stat-label">信息总数</span>
          <span class="stat-icon" style="--tone:#2563eb"><el-icon><Box /></el-icon></span>
        </div>
        <div class="stat-value">{{ stats.total }}</div>
        <div class="stat-foot">寻物 {{ stats.lostCount }} 条 · 招领 {{ stats.foundCount }} 条</div>
      </article>
      <article class="stat-card">
        <div class="stat-top">
          <span class="stat-label">待认领</span>
          <span class="stat-icon" style="--tone:#f59e0b"><el-icon><Clock /></el-icon></span>
        </div>
        <div class="stat-value">{{ stats.open }}</div>
        <div class="stat-foot">需要更多同学帮忙留意</div>
      </article>
      <article class="stat-card">
        <div class="stat-top">
          <span class="stat-label">已归还</span>
          <span class="stat-icon" style="--tone:#10b981"><el-icon><CircleCheck /></el-icon></span>
        </div>
        <div class="stat-value">{{ stats.returned }}</div>
        <div class="stat-foot">物归原主，感谢热心同学</div>
      </article>
      <article class="stat-card">
        <div class="stat-top">
          <span class="stat-label">近 7 天新增</span>
          <span class="stat-icon" style="--tone:#8b5cf6"><el-icon><TrendCharts /></el-icon></span>
        </div>
        <div class="stat-value">{{ stats.recentWeek }}</div>
        <div class="stat-foot">认领中 {{ stats.claimed }} 条</div>
      </article>
    </section>

    <section class="dash-grid">
      <div class="card">
        <div class="card-head">
          <h2><el-icon><Histogram /></el-icon>物品分类分布</h2>
          <el-button link type="primary" @click="$router.push('/heatmap')">查看看板 →</el-button>
        </div>
        <div class="card-body">
          <div v-if="stats.categoryStats?.length" ref="chartEl" class="chart"></div>
          <div v-else class="empty-panel"><span class="emoji">📊</span><strong>暂无统计数据</strong>发布信息后这里会显示分类分布</div>
        </div>
      </div>

      <div class="card">
        <div class="card-head">
          <h2><el-icon><Clock /></el-icon>最新发布</h2>
          <el-button link type="primary" @click="$router.push('/items')">全部 →</el-button>
        </div>
        <div class="card-body" style="padding-top: 4px">
          <div v-for="it in latest" :key="it.id" class="match-item">
            <span class="cell-thumb" style="width: 42px; height: 42px">
              <img v-if="it.imageUrl" :src="it.imageUrl" :alt="it.title" />
              <span v-else>{{ it.categoryIcon || '📦' }}</span>
            </span>
            <div class="match-info">
              <router-link :to="`/items/${it.id}`">{{ it.title }}</router-link>
              <div class="meta-row">{{ it.typeLabel }} · {{ it.location }}</div>
            </div>
            <span class="badge" :class="statusClass(it.status)">{{ it.statusLabel }}</span>
          </div>
          <div v-if="!latest.length" class="empty-panel"><span class="emoji">🗂️</span><strong>还没有任何信息</strong></div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { insightApi, itemApi } from '../../api'

const stats = reactive({ total: 0, open: 0, returned: 0, recentWeek: 0, lostCount: 0, foundCount: 0, claimed: 0, categoryStats: [] })
const latest = ref([])
const chartEl = ref()
let chart

function statusClass(status) {
  return status === 'OPEN' ? 'status-open' : status === 'CLAIMED' ? 'status-claimed' : 'status-returned'
}

function renderChart() {
  if (!chartEl.value || !stats.categoryStats?.length) return
  if (!chart) chart = echarts.init(chartEl.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 36, right: 18, top: 20, bottom: 26 },
    xAxis: {
      type: 'category',
      data: stats.categoryStats.map((c) => c.name),
      axisLabel: { color: '#64748b', fontSize: 11, interval: 0 },
      axisLine: { lineStyle: { color: '#e2e8f0' } }
    },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { color: '#64748b' }, splitLine: { lineStyle: { color: '#eef2f7' } } },
    series: [{
      name: '信息数',
      type: 'bar',
      barMaxWidth: 28,
      data: stats.categoryStats.map((c) => c.count),
      itemStyle: { color: '#3b82f6', borderRadius: [6, 6, 0, 0] },
      label: { show: true, position: 'top', color: '#334155' }
    }]
  })
}

async function load() {
  try {
    const [s, page] = await Promise.all([
      insightApi.stats(),
      itemApi.list({ page: 0, size: 6 })
    ])
    Object.assign(stats, s)
    latest.value = page.content || []
    await nextTick()
    renderChart()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function onResize() {
  chart?.resize()
}

onMounted(() => {
  load()
  window.addEventListener('resize', onResize)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chart?.dispose()
})
</script>
