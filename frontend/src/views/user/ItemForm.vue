<template>
  <div>
    <div class="page-head">
      <div>
        <h1>{{ isEdit ? '编辑失物招领信息' : '发布失物招领信息' }}</h1>
        <p>请尽量填写准确的物品特征、地点与时间，方便失主与拾得者核对</p>
      </div>
      <div class="page-actions">
        <el-button @click="$router.push('/items')">← 返回列表</el-button>
      </div>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" v-loading="loading">
      <div class="detail-grid">
        <div class="card">
          <div class="card-head">
            <h2><el-icon><Box /></el-icon>基本信息</h2>
            <span class="hint">决定信息类型的归属与展示方式</span>
          </div>
          <div class="card-body">
            <el-form-item label="信息类型" prop="type">
              <el-radio-group v-model="form.type">
                <el-radio-button value="LOST">寻物启事（我丢了东西）</el-radio-button>
                <el-radio-button value="FOUND">失物招领（我捡到东西）</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="物品名称" prop="title">
              <el-input v-model="form.title" placeholder="例如：黑色折叠雨伞 / 校园一卡通" maxlength="60" show-word-limit />
            </el-form-item>
            <div class="form-grid">
              <el-form-item label="物品分类" prop="categoryId">
                <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                  <el-option v-for="c in categories" :key="c.id" :label="`${c.icon} ${c.name}`" :value="c.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="丢失 / 拾得地点" prop="location">
                <el-input v-model="form.location" placeholder="例如：图书馆三楼自习区" maxlength="80" />
              </el-form-item>
            </div>
            <el-form-item label="丢失 / 拾得时间" prop="eventDate">
              <el-date-picker
                v-model="form.eventDate"
                type="datetime"
                placeholder="请选择时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DDTHH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="详细描述" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="4"
                maxlength="500"
                show-word-limit
                placeholder="请描述物品的颜色、品牌、外观特征、是否有贴纸或刻字等，便于核对身份"
              />
            </el-form-item>
            <el-form-item label="物品照片（可从内置图库选择或填写图片地址）" prop="imageUrl">
              <el-input v-model="form.imageUrl" placeholder="例如：/img/items/umbrella.jpg，留空则显示分类图标" maxlength="200" />
              <div class="image-preview" v-if="form.imageUrl" style="margin-top: 10px">
                <el-image :src="form.imageUrl" fit="cover" style="width: 180px; height: 120px; border-radius: 10px" />
              </div>
              <div class="gallery">
                <button
                  v-for="img in gallery"
                  :key="img.url"
                  type="button"
                  class="gallery-item"
                  :class="{ active: form.imageUrl === img.url }"
                  :title="img.label"
                  @click="form.imageUrl = img.url"
                >
                  <img :src="img.url" :alt="img.label" loading="lazy" />
                </button>
              </div>
            </el-form-item>
          </div>
        </div>

        <div>
          <div class="card" style="margin-bottom: 16px">
            <div class="card-head"><h2><el-icon><User /></el-icon>联系方式</h2></div>
            <div class="card-body">
              <el-form-item label="联系人" prop="contactName">
                <el-input v-model="form.contactName" placeholder="例如：林晓 / 图书馆前台" maxlength="30" />
              </el-form-item>
              <el-form-item label="联系电话" prop="contactPhone">
                <el-input v-model="form.contactPhone" placeholder="11 位手机号" maxlength="11" />
              </el-form-item>
            </div>
          </div>

          <div class="card" style="margin-bottom: 16px">
            <div class="card-head">
              <h2><el-icon><Lock /></el-icon>认领验证（选填）</h2>
              <span class="hint">只有真正的主人才能答对</span>
            </div>
            <div class="card-body">
              <el-form-item label="验证问题" prop="verifyQuestion">
                <el-input v-model="form.verifyQuestion" placeholder="例如：伞柄的防滑胶是什么颜色？" maxlength="60" />
              </el-form-item>
              <el-form-item label="验证答案" prop="verifyAnswer">
                <el-input v-model="form.verifyAnswer" placeholder="例如：灰色" maxlength="60" />
                <div v-if="isEdit" class="auth-sub" style="margin: 4px 0 0">留空则保持原来的验证答案不变</div>
              </el-form-item>
            </div>
          </div>

          <el-button type="primary" size="large" style="width: 100%" :loading="saving" @click="submit">
            {{ isEdit ? '保存修改' : '发布信息' }}
          </el-button>
        </div>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { categoryApi, itemApi } from '../../api'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const formRef = ref()
const loading = ref(false)
const saving = ref(false)
const categories = ref([])

const form = reactive({
  title: '', type: 'LOST', categoryId: null, location: '', eventDate: '', description: '',
  contactName: '', contactPhone: '', verifyQuestion: '', verifyAnswer: '', imageUrl: ''
})

const rules = {
  title: [{ required: true, message: '请填写物品名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择信息类型', trigger: 'change' }],
  categoryId: [{ required: true, message: '请选择物品分类', trigger: 'change' }],
  location: [{ required: true, message: '请填写丢失 / 拾得地点', trigger: 'blur' }],
  eventDate: [{ required: true, message: '请选择丢失 / 拾得时间', trigger: 'change' }],
  contactName: [{ required: true, message: '请填写联系人', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请填写联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入 11 位有效手机号', trigger: 'blur' }
  ]
}

const gallery = [
  { url: '/img/items/umbrella.jpg', label: '黑色雨伞' },
  { url: '/img/items/card.jpg', label: '校园卡' },
  { url: '/img/items/earbuds-case.jpg', label: '耳机充电盒' },
  { url: '/img/items/earpods.jpg', label: '无线耳机' },
  { url: '/img/items/keys.jpg', label: '钥匙串' },
  { url: '/img/items/textbook.jpg', label: '教材' },
  { url: '/img/items/backpack.jpg', label: '双肩包' },
  { url: '/img/items/glasses.jpg', label: '近视眼镜' },
  { url: '/img/items/usb-drive.jpg', label: 'U 盘' },
  { url: '/img/items/thermos.jpg', label: '保温杯' },
  { url: '/img/items/jacket.jpg', label: '运动外套' }
]

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const payload = { ...form }
    const saved = isEdit.value
      ? await itemApi.update(route.params.id, payload)
      : await itemApi.create(payload)
    ElMessage.success(isEdit.value ? '信息已更新' : '信息发布成功')
    router.push(`/items/${saved.id}`)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  loading.value = true
  try {
    categories.value = await categoryApi.list()
    if (isEdit.value) {
      const it = await itemApi.get(route.params.id)
      Object.assign(form, {
        title: it.title || '',
        type: it.type || 'LOST',
        categoryId: it.categoryId,
        location: it.location || '',
        eventDate: it.eventDateIso || '',
        description: it.description || '',
        contactName: it.contactName || '',
        contactPhone: it.contactPhone || '',
        verifyQuestion: it.verifyQuestion || '',
        verifyAnswer: '',
        imageUrl: it.imageUrl || ''
      })
    }
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.gallery { display: grid; grid-template-columns: repeat(auto-fill, minmax(92px, 1fr)); gap: 8px; margin-top: 8px; width: 100%; }
.gallery-item { padding: 0; border: 2px solid transparent; border-radius: 10px; overflow: hidden; background: #eef3fa; cursor: pointer; line-height: 0; }
.gallery-item img { width: 100%; height: 66px; object-fit: cover; display: block; }
.gallery-item.active { border-color: var(--brand-600); box-shadow: 0 0 0 3px rgba(37, 99, 235, .16); }
.gallery-item:hover { border-color: #c7d9f8; }
</style>
