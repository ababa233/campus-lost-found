<template>
  <div>
    <div class="page-head">
      <div>
        <h1>失物招领</h1>
        <p>浏览、检索校园内的寻物启事与失物招领信息</p>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="$router.push('/items/new')">发布信息</el-button>
      </div>
    </div>

    <div class="toolbar">
      <div class="field grow">
        <label>关键词</label>
        <el-input v-model="query.keyword" placeholder="搜索物品名称、地点、联系人…" clearable @keyup.enter="search" />
      </div>
      <div class="field">
        <label>信息类型</label>
        <el-select v-model="query.type" placeholder="全部类型" clearable style="width: 150px">
          <el-option label="寻物启事" value="LOST" />
          <el-option label="失物招领" value="FOUND" />
        </el-select>
      </div>
      <div class="field">
        <label>处理状态</label>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px">
          <el-option label="待认领" value="OPEN" />
          <el-option label="认领中" value="CLAIMED" />
          <el-option label="已归还" value="RETURNED" />
        </el-select>
      </div>
      <div class="field">
        <label>物品分类</label>
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 160px">
          <el-option v-for="c in categories" :key="c.id" :label="`${c.icon} ${c.name}`" :value="c.id" />
        </el-select>
      </div>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="result-meta">
      <span>共找到 <strong>{{ total }}</strong> 条信息，第 <strong>{{ query.page }}</strong> / <strong>{{ totalPages || 1 }}</strong> 页</span>
      <el-tag v-if="hasFilter" size="small" type="info" effect="plain">已应用筛选条件</el-tag>
    </div>

    <div v-loading="loading">
      <div class="item-grid" v-if="items.length">
        <article class="item-card" v-for="it in items" :key="it.id">
          <router-link class="item-cover" :to="`/items/${it.id}`">
            <img v-if="it.imageUrl" :src="it.imageUrl" :alt="it.title" loading="lazy" />
            <span v-else style="display: grid; place-items: center; height: 100%; font-size: 46px">{{ it.categoryIcon || '📦' }}</span>
            <span class="badge" :class="typeClass(it.type)">{{ it.typeLabel }}</span>
            <span class="badge right" :class="statusClass(it.status)">{{ it.statusLabel }}</span>
          </router-link>
          <div class="item-body">
            <h3 class="item-title"><router-link :to="`/items/${it.id}`">{{ it.title }}</router-link></h3>
            <p class="item-desc">{{ it.description || '暂无详细描述' }}</p>
            <div class="meta-row"><el-icon><Location /></el-icon><span>{{ it.location }}</span></div>
            <div class="meta-row"><el-icon><Clock /></el-icon><span>{{ it.eventDate }}</span></div>
            <div class="item-foot">
              <span class="who"><span class="avatar">{{ (it.contactName || '?').slice(0, 1) }}</span>{{ it.contactName }}</span>
              <el-button size="small" @click="$router.push(`/items/${it.id}`)">详情 →</el-button>
            </div>
          </div>
        </article>
      </div>

      <div class="empty-panel card" v-else-if="!loading">
        <span class="emoji">🔍</span>
        <strong>没有找到符合条件的信息</strong>
        可以尝试更换关键词、清空筛选条件，或发布一条新的失物招领信息。
      </div>
    </div>

    <div class="pager" v-if="totalPages > 1">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="query.size"
        v-model:current-page="query.page"
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { categoryApi, itemApi } from '../../api'

const loading = ref(false)
const items = ref([])
const total = ref(0)
const totalPages = ref(0)
const categories = ref([])
const query = reactive({ keyword: '', type: '', status: '', categoryId: '', page: 1, size: 12 })

const hasFilter = computed(() => !!(query.keyword || query.type || query.status || query.categoryId))

function typeClass(type) { return type === 'LOST' ? 'type-lost' : 'type-found' }
function statusClass(status) { return status === 'OPEN' ? 'status-open' : status === 'CLAIMED' ? 'status-claimed' : 'status-returned' }

async function load() {
  loading.value = true
  try {
    const params = {
      page: query.page - 1,
      size: query.size,
      keyword: query.keyword || undefined,
      type: query.type || undefined,
      status: query.status || undefined,
      categoryId: query.categoryId || undefined
    }
    const page = await itemApi.list(params)
    items.value = page.content || []
    total.value = page.totalElements || 0
    totalPages.value = page.totalPages || 0
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  query.keyword = ''
  query.type = ''
  query.status = ''
  query.categoryId = ''
  query.page = 1
  load()
}

onMounted(async () => {
  try {
    categories.value = await categoryApi.list()
  } catch (e) {
    ElMessage.error(e.message)
  }
  load()
})
</script>
