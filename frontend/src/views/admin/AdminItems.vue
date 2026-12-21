<template>
  <div>
    <div class="page-head">
      <div>
        <h1>信息管理</h1>
        <p>查看全部失物招领信息，调整状态或删除违规记录</p>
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
        <el-select v-model="query.type" placeholder="全部类型" clearable style="width: 140px">
          <el-option label="寻物启事" value="LOST" />
          <el-option label="失物招领" value="FOUND" />
        </el-select>
      </div>
      <div class="field">
        <label>处理状态</label>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
          <el-option label="待认领" value="OPEN" />
          <el-option label="认领中" value="CLAIMED" />
          <el-option label="已归还" value="RETURNED" />
        </el-select>
      </div>
      <div class="field">
        <label>物品分类</label>
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 150px">
          <el-option v-for="c in categories" :key="c.id" :label="`${c.icon} ${c.name}`" :value="c.id" />
        </el-select>
      </div>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="card admin-table-card" v-loading="loading">
      <div class="card-body">
        <el-table :data="items" style="width: 100%">
          <el-table-column label="物品" min-width="230">
            <template #default="{ row }">
              <div class="cell-item">
                <span class="cell-thumb">
                  <img v-if="row.imageUrl" :src="row.imageUrl" :alt="row.title" />
                  <span v-else>{{ row.categoryIcon || '📦' }}</span>
                </span>
                <router-link :to="`/items/${row.id}`">{{ row.title }}</router-link>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="类型" width="100">
            <template #default="{ row }"><span class="badge" :class="row.type === 'LOST' ? 'type-lost' : 'type-found'">{{ row.typeLabel }}</span></template>
          </el-table-column>
          <el-table-column label="状态" width="96">
            <template #default="{ row }"><span class="badge" :class="statusClass(row.status)">{{ row.statusLabel }}</span></template>
          </el-table-column>
          <el-table-column prop="categoryName" label="分类" width="100" />
          <el-table-column prop="location" label="地点" min-width="140" />
          <el-table-column prop="contactName" label="联系人" width="100" />
          <el-table-column label="操作" width="260">
            <template #default="{ row }">
              <div style="display: flex; align-items: center; gap: 6px; flex-wrap: wrap">
                <el-select v-model="row._nextStatus" size="small" style="width: 92px">
                  <el-option label="待认领" value="OPEN" />
                  <el-option label="认领中" value="CLAIMED" />
                  <el-option label="已归还" value="RETURNED" />
                </el-select>
                <el-button size="small" @click="updateStatus(row)">更新</el-button>
                <el-button size="small" type="danger" plain @click="remove(row)">删除</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div v-if="!items.length && !loading" class="empty-panel"><span class="emoji">🔍</span><strong>没有找到信息</strong>请调整筛选条件后重试。</div>
        <div class="pager" v-if="totalPages > 1">
          <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="query.size" v-model:current-page="query.page" @current-change="load" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { categoryApi, itemApi } from '../../api'

const loading = ref(false)
const items = ref([])
const categories = ref([])
const total = ref(0)
const totalPages = ref(0)
const query = reactive({ keyword: '', type: '', status: '', categoryId: '', page: 1, size: 10 })

function statusClass(status) { return status === 'OPEN' ? 'status-open' : status === 'CLAIMED' ? 'status-claimed' : 'status-returned' }

async function load() {
  loading.value = true
  try {
    const page = await itemApi.list({
      page: query.page - 1, size: query.size,
      keyword: query.keyword || undefined, type: query.type || undefined,
      status: query.status || undefined, categoryId: query.categoryId || undefined
    })
    items.value = (page.content || []).map((it) => ({ ...it, _nextStatus: it.status }))
    total.value = page.totalElements || 0
    totalPages.value = page.totalPages || 0
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function search() { query.page = 1; load() }
function reset() { query.keyword = ''; query.type = ''; query.status = ''; query.categoryId = ''; query.page = 1; load() }

async function updateStatus(row) {
  try {
    await itemApi.changeStatus(row.id, row._nextStatus)
    ElMessage.success('状态已更新')
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.title}」吗？删除后不可恢复。`, '删除确认', { type: 'warning' })
    await itemApi.remove(row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message || '删除失败')
  }
}

onMounted(async () => {
  try {
    categories.value = await categoryApi.list()
  } catch (e) { ElMessage.error(e.message) }
  load()
})
</script>
