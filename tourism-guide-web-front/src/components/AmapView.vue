<template>
  <div class="amap-wrapper">
    <div ref="mapContainer" class="amap-container" :style="{ height: height }"></div>
    <div v-if="loading" class="amap-loading">地图加载中...</div>
    <div v-if="error" class="amap-error">{{ error }}</div>
    <el-button v-if="!loading && !error" class="locate-btn" size="small" circle @click="locateMe" title="定位到我的位置">
      <el-icon><Aim /></el-icon>
    </el-button>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { loadAmap } from '../utils/amap'
import { Aim } from '@element-plus/icons-vue'

const props = defineProps({
  markers: { type: Array, default: () => [] },
  center: { type: Array, default: null },
  zoom: { type: Number, default: 12 },
  showToolbar: { type: Boolean, default: true },
  height: { type: String, default: '400px' }
})

const emit = defineEmits(['markerClick'])

const mapContainer = ref(null)
const loading = ref(true)
const error = ref('')
let map = null
let infoWindow = null
let existingMarkers = []

onMounted(async () => {
  try {
    await loadAmap()
    await nextTick()
    initMap()
  } catch (e) {
    loading.value = false
    error.value = '地图加载失败，请刷新页面重试'
  }
})

onUnmounted(() => {
  if (map) map.destroy()
})

watch(() => props.markers, () => {
  if (map) updateMarkers()
}, { deep: true })

function initMap() {
  const center = props.center || [116.397428, 39.90923] // 默认北京
  map = new window.AMap.Map(mapContainer.value, {
    zoom: props.zoom,
    center: center,
    resizeEnable: true
  })

  if (props.showToolbar) {
    map.addControl(new window.AMap.Scale())
    map.addControl(new window.AMap.ToolBar({ position: 'RT' }))
  }

  infoWindow = new window.AMap.InfoWindow({ offset: new window.AMap.Pixel(0, -30) })

  if (props.markers.length) updateMarkers()

  loading.value = false
}

function updateMarkers() {
  // 清除旧标记
  existingMarkers.forEach(m => m.setMap(null))
  existingMarkers = []

  if (!props.markers.length) return

  const bounds = []
  props.markers.forEach(item => {
    const position = [item.longitude || item.lng, item.latitude || item.lat]
    if (!position[0] || !position[1]) return

    const marker = new window.AMap.Marker({
      position,
      title: item.name || item.title,
      animation: 'AMAP_ANIMATION_DROP'
    })

    marker.on('click', () => {
      const content = `<div style="padding:8px 12px;min-width:120px">
        <h4 style="margin:0 0 6px;font-size:14px">${item.name || item.title}</h4>
        ${item.city ? `<p style="margin:0;font-size:12px;color:#909399">${item.city}</p>` : ''}
        ${item.address ? `<p style="margin:2px 0;font-size:12px;color:#606266">${item.address}</p>` : ''}
        <a href="${item.link || '#'}" style="font-size:12px;color:#409eff">查看详情 →</a>
      </div>`
      infoWindow.setContent(content)
      infoWindow.open(map, marker.getPosition())
      emit('markerClick', item)
    })

    marker.setMap(map)
    existingMarkers.push(marker)
    bounds.push(position)
  })

  // 自适应视野
  if (bounds.length > 1) {
    map.setFitView(bounds, false, [60, 60, 60, 60])
  } else if (bounds.length === 1) {
    map.setZoomAndCenter(props.zoom, bounds[0])
  }
}

function locateMe() {
  if (!window.AMap.Geolocation) {
    window.AMap.plugin('AMap.Geolocation', () => locateMe())
    return
  }
  const geolocation = new window.AMap.Geolocation({
    enableHighAccuracy: true,
    timeout: 10000
  })
  geolocation.getCurrentPosition((status, result) => {
    if (status === 'complete') {
      const pos = [result.position.lng, result.position.lat]
      map.setCenter(pos)
      const marker = new window.AMap.Marker({
        position: pos,
        icon: new window.AMap.Icon({
          size: new window.AMap.Size(24, 24),
          image: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_b.png',
          imageSize: new window.AMap.Size(24, 24)
        })
      })
      marker.setMap(map)
    }
  })
}

defineExpose({ searchRoute, map, locateMe })
</script>

<style scoped>
.amap-wrapper {
  position: relative;
  border-radius: 8px;
  overflow: hidden;
}
.amap-container {
  width: 100%;
  height: 400px;
}
.amap-loading, .amap-error {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  display: flex; align-items: center; justify-content: center;
  background: #f5f7fa; color: #909399; font-size: 14px;
}
.amap-error { color: #f56c6c; }
.locate-btn { position: absolute; bottom: 12px; right: 12px; z-index: 10; }
</style>
