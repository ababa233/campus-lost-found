<template>
  <div>
    <div class="page-head">
      <div>
        <h1>用户管理</h1>
        <p>查看已注册账号，可启用或停用普通用户账号</p>
      </div>
    </div>

    <div class="card admin-table-card" v-loading="loading">
      <div class="card-body">
        <el-table :data="users" style="width: 100%">
          <el-table-column label="用户" min-width="180">
            <template #default="{ row }">
              <div class="cell-item">
                <span class="cell-thumb avatar-square">{{ (row.displayName || row.username || '?').slice(0, 1) }}</span>
                <span>{{ row.displayName || row.username }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="用户名" min-width="130" />
          <el-table-column prop="email" label="邮箱" min-width="200" />
          <el-table-column label="角色" width="100">
            <template #default="{ row }">
              <span class="badge" :class="row.role === 'ADMIN' ? 'role-admin' : 'type-found'">{{ row.roleLabel }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <span class="badge" :class="row.enabled ? 'status-returned' : 'status-open'">{{ row.enabled ? '正常' : '已停用' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="注册时间" width="160" />
          <el-table-column label="操作" width="140">
            <template #default="{ row }">
              <span v-if="row.username === authState.user?.username" style="color: var(--muted); font-size: 12px">当前账号</span>
              <el-button v-else size="small" :type="row.enabled ? 'danger' : 'primary'" plain @click="toggle(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!users.length && !loading" class="empty-panel"><span class="emoji">👤</span><strong>暂无用户</strong></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '../../api'
import { authState } from '../../stores/auth'

const loading = ref(false)
const users = ref([])

async function load() {
  loading.value = true
  try {
    users.value = await adminApi.users()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function toggle(row) {
  try {
    await ElMessageBox.confirm(`确定${row.enabled ? '停用' : '启用'}「${row.username}」吗？`, '确认操作', { type: 'warning' })
    await adminApi.toggleUser(row.id)
    ElMessage.success('用户状态已更新')
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message || '操作失败')
  }
}

onMounted(load)
</script>
