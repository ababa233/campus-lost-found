<template>
  <div>
    <div class="page-head">
      <div>
        <h1>智能配对</h1>
        <p>系统自动把「寻物启事」与「失物招领」做特征比对，帮你找到最可能是同一件物品的记录</p>
      </div>
      <div class="page-actions">
        <el-button @click="$router.push('/items')">浏览全部信息</el-button>
        <el-button type="primary" @click="$router.push('/items/new')">发布信息</el-button>
      </div>
    </div>

    <div class="card" style="margin-bottom: 18px">
      <div class="card-head">
        <h2><el-icon><MagicStick /></el-icon>配对是怎么算出来的</h2>
        <span class="hint">共 {{ pairs.length }} 条寻物启事，{{ matchedCount }} 条找到了候选</span>
      </div>
      <div class="card-body">
        <div class="stat-grid" style="margin-bottom: 0">
          <div class="info-cell"><div class="k">分类一致</div><div class="v">28 分</div></div>
          <div class="info-cell"><div class="k">文本特征（2-gram + Jaccard）</div><div class="v">40 分</div></div>
          <div class="info-cell"><div class="k">地点相关</div><div class="v">22 分</div></div>
          <div class="info-cell"><div class="k">时间接近</div><div class="v">10 分</div></div>
        </div>
      </div>
    </div>

    <div v-loading="loading">
      <div class="card" v-for="pair in pairs" :key="pair.item.id" style="margin-bottom: 16px">
        <div class="card-head">
          <div>
            <h2><el-icon><Search /></el-icon> {{ pair.item.title }}</h2>
            <div class="meta-row" style="margin-top: 4px">
              <el-icon><Location /></el-icon>{{ pair.item.location }} · {{ pair.item.eventDate }}
              <span class="badge" :class="pair.item.type === 'LOST' ? 'type-lost' : 'type-found'" style="margin-left: 6px">{{ pair.item.typeLabel }}</span>
              <span class="badge" :class="statusClass(pair.item.status)" style="margin-left: 4px">{{ pair.item.statusLabel }}</span>
            </div>
          </div>
          <span class="badge status-open" v-if="pair.matches?.length">最佳匹配 {{ pair.matches[0].score }}%</span>
        </div>
        <div class="card-body">
          <div v-if="pair.matches?.length">
            <div class="match-item" v-for="m in pair.matches" :key="m.id">
              <span class="match-score">{{ m.score }}%</span>
              <div class="match-info">
                <router-link :to="`/items/${m.id}`">{{ m.title }}</router-link>
                <div class="meta-row">{{ m.location }} · {{ m.eventDateText }} · {{ m.statusLabel }}</div>
                <div class="reason-tags">
                  <span class="reason-tag" v-for="r in m.reasons" :key="r">{{ r }}</span>
                </div>
              </div>
              <el-button size="small" @click="$router.push(`/items/${m.id}`)">查看</el-button>
            </div>
          </div>
          <div v-else class="desc-block">暂无达到阈值（35 分）的候选记录。</div>
        </div>
      </div>

      <div class="empty-panel card" v-if="!loading && !pairs.length">
        <span class="emoji">🔗</span><strong>暂无可配对的寻物启事</strong>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { insightApi } from '../../api'

const loading = ref(false)
const pairs = ref([])
const matchedCount = computed(() => pairs.value.filter((p) => p.matches?.length).length)
function statusClass(status) { return status === 'OPEN' ? 'status-open' : status === 'CLAIMED' ? 'status-claimed' : 'status-returned' }

onMounted(async () => {
  loading.value = true
  try {
    pairs.value = await insightApi.matchesOverview()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})
</script>
