<template>
  <div>
    <div class="page-head">
      <div>
        <h1>分类管理</h1>
        <p>维护物品分类；被失物信息引用的分类不能删除</p>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="openCreate">新建分类</el-button>
      </div>
    </div>

    <div class="card admin-table-card" v-loading="loading">
      <div class="card-body">
        <el-table :data="categories" style="width: 100%">
          <el-table-column label="图标" width="70">
            <template #default="{ row }"><span style="font-size: 22px">{{ row.icon }}</span></template>
          </el-table-column>
          <el-table-column prop="name" label="分类名称" min-width="140" />
          <el-table-column prop="description" label="分类说明" min-width="220" />
          <el-table-column prop="sortOrder" label="排序" width="80" />
          <el-table-column label="关联信息" width="110">
            <template #default="{ row }"><span class="badge status-open">{{ row.itemCount }} 条</span></template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button size="small" @click="openEdit(row)">编辑</el-button>
              <el-button size="small" type="danger" plain @click="remove(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!categories.length && !loading" class="empty-panel"><span class="emoji">🏷️</span><strong>还没有任何分类</strong></div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新建分类'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" maxlength="20" placeholder="例如：图书资料" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="分类图标" prop="icon">
            <el-input v-model="form.icon" maxlength="8" placeholder="例如：📚" />
          </el-form-item>
          <el-form-item label="显示排序" prop="sortOrder">
            <el-input-number v-model="form.sortOrder" :min="0" :max="999" style="width: 100%" />
          </el-form-item>
        </div>
        <el-form-item label="分类说明" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="100" placeholder="简单描述该分类包含哪些物品" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { categoryApi } from '../../api'

const loading = ref(false)
const saving = ref(false)
const categories = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const formRef = ref()
const form = reactive({ name: '', icon: '📦', description: '', sortOrder: 0 })
const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  icon: [{ max: 8, message: '图标不超过 8 个字符', trigger: 'blur' }],
  description: [{ max: 100, message: '分类说明不超过 100 个字符', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    categories.value = await categoryApi.list()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  isEdit.value = false
  editingId.value = null
  Object.assign(form, { name: '', icon: '📦', description: '', sortOrder: 0 })
  dialogVisible.value = true
}
function openEdit(row) {
  isEdit.value = true
  editingId.value = row.id
  Object.assign(form, { name: row.name, icon: row.icon, description: row.description || '', sortOrder: row.sortOrder || 0 })
  dialogVisible.value = true
}

async function save() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await categoryApi.update(editingId.value, { ...form })
      ElMessage.success('分类已更新')
    } else {
      await categoryApi.create({ ...form })
      ElMessage.success('分类已创建')
    }
    dialogVisible.value = false
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除分类「${row.name}」吗？`, '删除确认', { type: 'warning' })
    await categoryApi.remove(row.id)
    ElMessage.success('分类已删除')
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message || '删除失败')
  }
}

onMounted(load)
</script>
