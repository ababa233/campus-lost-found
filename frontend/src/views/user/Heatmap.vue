<template>
  <div>
    <div class="page-head">
      <div>
        <h1>失物热力</h1>
        <p>按校园区域统计寻物与招领数量，帮助了解高频丢失地点</p>
      </div>
      <div class="page-actions">
        <el-button @click="$router.push('/map')">校园地图 →</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-top"><span class="stat-label">累计信息</span><span class="stat-icon" style="--tone:#2563eb"><el-icon><Box /></el-icon></span></div>
        <div class="stat-value">{{ total }}</div>
        <div class="stat-foot">9 个校园区域</div>
      </div>
      <div class="stat-card">
        <div class="stat-top"><span class="stat-label">最高区域</span><span class="stat-icon" style="--tone:#f59e0b"><el-icon><Location /></el-icon></span></div>
        <div class="stat-value" style="font-size: 22px">{{ topZone?.name || '—' }}</div>
        <div class="stat-foot">共 {{ topZone?.total || 0 }} 条信息</div>
      </div>
      <div class="stat-card">
        <div class="stat-top"><span class="stat-label">有记录区域</span><span class="stat-icon" style="--tone:#10b981"><el-icon><MapLocation /></el-icon></span></div>
        <div class="stat-value">{{ activeZones }}</div>
        <div class="stat-foot">共 {{ zones.length }} 个区域</div>
      </div>
      <div class="stat-card">
        <div class="stat-top"><span class="stat-label">寻物 / 招领</span><span class="stat-icon" style="--tone:#8b5cf6"><el-icon><DataAnalysis /></el-icon></span></div>
        <div class="stat-value" style="font-size: 22px">{{ lostTotal }} / {{ foundTotal }}</div>
        <div class="stat-foot">按信息类型汇总</div>
      </div>
    </div>

    <div class="dash-grid">
      <div class="card">
        <div class="card-head"><h2><el-icon><Histogram /></el-icon>区域对比图表</h2><span class="hint">ECharts 堆叠柱状图</span></div>
        <div class="card-body">
          <div ref="chartEl" class="chart"></div>
        </div>
      </div>
      <div class="card">
        <div class="card-head"><h2><el-icon><DataAnalysis /></el-icon>区域热度排行</h2></div>
        <div class="card-body">
          <div v-for="z in sortedZones" :key="z.name" class="heat-row">
            <span class="heat-name">{{ z.icon }} {{ z.name }}</span>
            <span class="heat-track"><span class="heat-fill" :style="{ width: pct(z.total) + '%' }"></span></span>
            <span class="heat-count">{{ z.total }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { insightApi } from '../../api'

const zones = ref([])
const chartEl = ref()
let chart
const total = computed(() => zones.value.reduce((sum, z) => sum + (z.total || 0), 0))
const lostTotal = computed(() => zones.value.reduce((sum, z) => sum + (z.lost || 0), 0))
const foundTotal = computed(() => zones.value.reduce((sum, z) => sum + (z.found || 0), 0))
const activeZones = computed(() => zones.value.filter((z) => z.total > 0).length)
const sortedZones = computed(() => [...zones.value].sort((a, b) => b.total - a.total))
const topZone = computed(() => sortedZones.value[0])
const maxTotal = computed(() => Math.max(...zones.value.map((z) => z.total || 0), 1))

function pct(value) { return Math.round((value || 0) * 100 / maxTotal.value) }

function render() {
  if (!chartEl.value) return
  if (!chart) chart = echarts.init(chartEl.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 0, textStyle: { color: '#475569' } },
    grid: { left: 40, right: 16, top: 40, bottom: 34 },
    xAxis: { type: 'category', data: zones.value.map((z) => z.name), axisLabel: { color: '#64748b', fontSize: 11, interval: 0, rotate: 25 }, axisLine: { lineStyle: { color: '#e2e8f0' } } },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { color: '#64748b' }, splitLine: { lineStyle: { color: '#eef2f7' } } },
    series: [
      { name: '寻物启事', type: 'bar', stack: 'total', data: zones.value.map((z) => z.lost || 0), itemStyle: { color: '#f59e0b', borderRadius: [0, 0, 4, 4] } },
      { name: '失物招领', type: 'bar', stack: 'total', data: zones.value.map((z) => z.found || 0), itemStyle: { color: '#3b82f6', borderRadius: [4, 4, 0, 0] } }
    ]
  })
}

function onResize() { chart?.resize() }

onMounted(async () => {
  try {
    zones.value = await insightApi.zones()
    await nextTick()
    render()
  } catch (e) {
    ElMessage.error(e.message)
  }
  window.addEventListener('resize', onResize)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chart?.dispose()
})
</script>
