<template>
  <div>
    <div class="page-head">
      <div>
        <h1>校园地图</h1>
        <p>在地图上查看各区域失物招领分布，点击标记或右侧区域即可定位</p>
      </div>
      <div class="page-actions">
        <el-button @click="$router.push('/heatmap')">热力统计 →</el-button>
        <el-button type="primary" @click="$router.push('/items/new')">发布信息</el-button>
      </div>
    </div>

    <div class="map-layout">
      <div class="card">
        <div class="card-head">
          <h2><el-icon><MapLocation /></el-icon>杨林校区 · 失物位置分布</h2>
          <span class="hint">共 {{ total }} 条记录 · {{ onMapCount }} 个区域有标记</span>
        </div>
        <div class="card-body">
          <div ref="mapEl" class="map-box"></div>
          <div class="auth-sub" style="margin: 10px 0 0">地图为本地图片（1078 × 917），通过 Leaflet CRS.Simple 加载，不依赖在线瓦片。</div>
        </div>
      </div>

      <div class="card">
        <div class="card-head"><h2><el-icon><Location /></el-icon>区域索引</h2><span class="hint">点击定位</span></div>
        <div class="card-body">
          <div class="zone-list">
            <div class="zone-row" v-for="z in zones" :key="z.name" @click="focusZone(z.name)">
              <span>{{ z.icon }}</span>
              <span class="name">{{ z.name }}</span>
              <span class="count">{{ z.total }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import L from 'leaflet'
import { ElMessage } from 'element-plus'
import { insightApi } from '../../api'

const IMG_W = 1078
const IMG_H = 917
const zones = ref([])
const mapEl = ref()
const mapRef = ref(null)
const markers = {}
let mapInstance

const total = computed(() => zones.value.reduce((sum, z) => sum + z.total, 0))
const onMapCount = computed(() => zones.value.filter((z) => z.onMap).length)

function initMap() {
  mapInstance = L.map(mapEl.value, {
    crs: L.CRS.Simple,
    minZoom: -1.5,
    maxZoom: 1.5,
    zoomSnap: 0.25,
    zoomControl: true,
    attributionControl: false,
    markerZoomAnimation: false,
    inertia: false
  })
  const SW = [0, 0]
  const NE = [IMG_H, IMG_W]
  const bounds = [SW, NE]
  L.imageOverlay('/img/campus-map.jpg', bounds).addTo(mapInstance)
  mapInstance.fitBounds(bounds, { padding: [8, 8] })
  mapInstance.setMaxBounds([[SW[0] - 80, SW[1] - 80], [NE[0] + 80, NE[1] + 80]])

  zones.value.forEach((z) => {
    if (!z.onMap) return
    const latlng = [IMG_H - z.mapY, z.mapX]
    const icon = L.divIcon({
      className: 'map-pin-wrap',
      html: `<div class="map-pin">${z.total}</div>`,
      iconSize: [34, 34],
      iconAnchor: [17, 17]
    })
    const marker = L.marker(latlng, { icon, title: z.name })
      .addTo(mapInstance)
      .bindPopup(`<strong>${z.icon} ${z.name}</strong><br/>寻物 ${z.lost} 条 · 招领 ${z.found} 条`)
    markers[z.name] = marker
  })
}

function focusZone(name) {
  const marker = markers[name]
  if (!marker || !mapInstance) return
  mapInstance.flyTo(marker.getLatLng(), 0.35, { duration: 0.6 })
  marker.openPopup()
}

onMounted(async () => {
  try {
    zones.value = await insightApi.zones()
    await nextTick()
    initMap()
  } catch (e) {
    ElMessage.error(e.message)
  }
})

onBeforeUnmount(() => {
  if (mapInstance) {
    mapInstance.remove()
    mapInstance = null
  }
})
</script>
