<template>
  <div v-loading="loading">
    <template v-if="item">
      <div class="page-head">
        <div>
          <h1>信息详情</h1>
          <p>核对物品信息后，通过验证问题认领，或直接联系发布者</p>
        </div>
        <div class="page-actions">
          <el-button @click="$router.push('/items')">← 返回列表</el-button>
          <el-button @click="$router.push(`/items/${item.id}/edit`)">编辑</el-button>
          <el-button type="danger" plain @click="remove">删除</el-button>
        </div>
      </div>

      <div class="detail-grid">
        <div>
          <div class="card">
            <div class="card-head">
              <div style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap">
                <span class="badge" :class="typeClass(item.type)">{{ item.typeLabel }}</span>
                <span class="badge" :class="statusClass(item.status)">{{ item.statusLabel }}</span>
                <span class="badge status-open">{{ item.categoryIcon }} {{ item.categoryName }}</span>
              </div>
              <span class="meta-row">浏览 {{ item.viewCount }} · 编号 #{{ item.id }}</span>
            </div>
            <div class="card-body">
              <h1 style="font-size: 23px; margin-bottom: 4px">{{ item.title }}</h1>
              <div class="meta-row" style="margin-bottom: 14px">
                <el-icon><Clock /></el-icon> 发布于 {{ item.createdAt }}
              </div>

              <div class="detail-hero" v-if="item.imageUrl">
                <img :src="item.imageUrl" :alt="item.title" />
              </div>

              <div class="section-title">物品描述</div>
              <div class="desc-block">{{ item.description || '发布者未填写详细描述，建议通过电话进一步确认物品特征。' }}</div>

              <div class="info-grid">
                <div class="info-cell">
                  <div class="k">丢失 / 拾得地点</div>
                  <div class="v">{{ item.location }}</div>
                </div>
                <div class="info-cell">
                  <div class="k">丢失 / 拾得时间</div>
                  <div class="v">{{ item.eventDate }}</div>
                </div>
                <div class="info-cell">
                  <div class="k">物品分类</div>
                  <div class="v">{{ item.categoryIcon }} {{ item.categoryName }}</div>
                </div>
                <div class="info-cell">
                  <div class="k">联系人</div>
                  <div class="v">{{ item.contactName }}</div>
                </div>
              </div>

              <div class="section-title">智能配对建议</div>
              <div v-if="matches.length">
                <div class="match-item" v-for="m in matches" :key="m.id">
                  <span class="match-score">{{ m.score }}%</span>
                  <div class="match-info">
                    <router-link :to="`/items/${m.id}`">{{ m.title }}</router-link>
                    <div class="meta-row">{{ m.location }} · {{ m.eventDateText }} · {{ m.statusLabel }}</div>
                    <div class="reason-tags">
                      <span class="reason-tag" v-for="r in m.reasons" :key="r">{{ r }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div v-else class="desc-block">暂未找到达到阈值的相似记录。</div>

              <div class="section-title">处理轨迹（{{ timeline.length }} 条）</div>
              <div v-if="timeline.length">
                <div class="timeline-item" v-for="e in timeline" :key="e.id">
                  <span class="timeline-dot"></span>
                  <div class="timeline-body">
                    <div class="timeline-note"><strong>{{ e.typeLabel }}</strong> · {{ e.note }}</div>
                    <div class="timeline-time">{{ e.createdAt }}</div>
                  </div>
                </div>
              </div>
              <div v-else class="desc-block">暂无处理记录。</div>
            </div>
          </div>
        </div>

        <aside>
          <div class="card" style="margin-bottom: 16px">
            <div class="card-head"><h2><el-icon><User /></el-icon>联系发布者</h2></div>
            <div class="card-body">
              <div class="info-cell" style="margin-bottom: 10px">
                <div class="k">联系人</div>
                <div class="v">{{ item.contactName }}</div>
              </div>
              <div class="info-cell">
                <div class="k">联系电话</div>
                <div class="v">{{ item.contactPhone }}</div>
                <div v-if="!item.contactVisible" class="k" style="margin-top: 4px">完成认领后展示完整号码</div>
              </div>

              <template v-if="item.status === 'OPEN'">
                <div class="section-title">认领验证</div>
                <div v-if="item.verifyRequired">
                  <div class="desc-block" style="margin-bottom: 8px">{{ item.verifyQuestion }}</div>
                  <el-input v-model="answer" placeholder="请输入验证答案，例如：灰色" />
                </div>
                <div v-else class="desc-block" style="margin-bottom: 8px">该信息未设置验证问题，可直接提交认领申请。</div>
                <el-button type="primary" style="width: 100%; margin-top: 10px" :loading="claiming" @click="claim">
                  我找到了它
                </el-button>
              </template>
            </div>
          </div>

          <div class="card" style="margin-bottom: 16px">
            <div class="card-head"><h2><el-icon><Refresh /></el-icon>状态流转</h2></div>
            <div class="card-body">
              <p style="font-size: 12.5px; color: var(--muted); margin-bottom: 10px">物品归还后请及时更新状态，方便其他同学了解处理进度。</p>
              <el-button v-if="item.status === 'CLAIMED'" style="width: 100%; margin-bottom: 8px" @click="changeStatus('OPEN')">标记为「待认领」</el-button>
              <el-button v-if="item.status !== 'CLAIMED'" type="primary" style="width: 100%; margin-bottom: 8px" @click="changeStatus('CLAIMED')">标记为「认领中」</el-button>
              <el-button type="success" style="width: 100%" @click="changeStatus('RETURNED')">标记为「已归还」</el-button>
            </div>
          </div>

          <div class="card">
            <div class="card-head"><h2><el-icon><Grid /></el-icon>扫码查看</h2></div>
            <div class="card-body qr-box">
              <img v-if="qr" :src="qr" alt="信息二维码" />
              <span style="font-size: 12px; color: var(--muted)">打印后粘贴在物品或公告栏，手机扫码即可打开本页</span>
            </div>
          </div>
        </aside>
      </div>
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import QRCode from 'qrcode'
import { itemApi } from '../../api'

const route = useRoute()
const router = useRouter()
const item = ref(null)
const timeline = ref([])
const matches = ref([])
const qr = ref('')
const answer = ref('')
const loading = ref(false)
const claiming = ref(false)

function typeClass(type) { return type === 'LOST' ? 'type-lost' : 'type-found' }
function statusClass(status) { return status === 'OPEN' ? 'status-open' : status === 'CLAIMED' ? 'status-claimed' : 'status-returned' }

async function load() {
  loading.value = true
  try {
    const id = route.params.id
    const [detail, events, matchList] = await Promise.all([
      itemApi.get(id),
      itemApi.timeline(id),
      itemApi.matches(id)
    ])
    item.value = detail
    timeline.value = events || []
    matches.value = matchList || []
    qr.value = await QRCode.toDataURL(`${window.location.origin}/items/${id}`, { width: 180, margin: 1 })
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function claim() {
  if (item.value.verifyRequired && !answer.value.trim()) {
    ElMessage.warning('请输入验证问题的答案')
    return
  }
  claiming.value = true
  try {
    await itemApi.claim(item.value.id, item.value.verifyRequired ? answer.value : null)
    ElMessage.success('认领验证通过，状态已更新为「认领中」')
    answer.value = ''
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    claiming.value = false
  }
}

async function changeStatus(status) {
  try {
    if (status === item.value.status) return
    await itemApi.changeStatus(item.value.id, status)
    ElMessage.success('状态已更新')
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function remove() {
  try {
    await ElMessageBox.confirm('确定删除这条失物招领信息吗？删除后不可恢复。', '删除确认', { type: 'warning' })
    await itemApi.remove(item.value.id)
    ElMessage.success('已删除该信息')
    router.push('/items')
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message || '删除失败')
  }
}

onMounted(load)
watch(() => route.params.id, (val, old) => {
  if (val && val !== old) load()
})
</script>
