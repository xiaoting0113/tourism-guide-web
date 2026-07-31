<template>
  <div class="plan-detail" v-loading="loading">
    <template v-if="plan">
      <div class="back-row">
        <el-button text @click="$router.push('/plan')">
          <el-icon><ArrowLeft /></el-icon> 返回行程列表
        </el-button>
      </div>
      <div class="detail-header">
        <div>
          <h1>{{ plan.title }}</h1>
          <div class="plan-meta">
            <el-tag type="primary" size="small">{{ plan.days }}个行程</el-tag>
            <el-tag v-if="plan.preferences" size="small">{{ prefLabel(plan.preferences) }}</el-tag>
            <el-tag :type="plan.isPublic ? 'success' : 'info'" size="small">
              {{ plan.isPublic ? '公开' : '私密' }}
            </el-tag>
            <span v-if="plan.startDate" class="date-text">{{ plan.startDate }} ~ {{ plan.endDate }}</span>
          </div>
        </div>
        <div class="header-actions">
          <el-button @click="doExport" :loading="exportLoading">
            <el-icon><Download /></el-icon> 导出
          </el-button>
          <el-button v-if="isOwner" :type="plan.isPublic ? 'warning' : 'success'"
            @click="doToggleShare" :loading="shareLoading">
            <el-icon><Share /></el-icon> {{ plan.isPublic ? '取消公开' : '公开' }}
          </el-button>
          <el-button v-if="isOwner" type="primary" @click="$router.push('/plan/edit/' + plan.id)">
            <el-icon><Edit /></el-icon> 编辑
          </el-button>
          <el-button v-if="isOwner" type="danger" @click="doDelete" :loading="delLoading">
            <el-icon><Delete /></el-icon> 删除
          </el-button>
          <el-button v-if="plan.isPublic" @click="doCopyLink">
            <el-icon><Link /></el-icon> 复制链接
          </el-button>
        </div>
      </div>

      <el-divider />

      <div v-if="Object.keys(days).length === 0" class="empty-state">
        <el-empty description="暂无行程详情" />
      </div>

      <div v-for="(items, dayNum) in days" :key="dayNum" class="day-section">
        <div class="timeline">
          <div v-for="(item, idx) in items" :key="item.id" class="timeline-item">
            <div class="timeline-content">
              <template v-if="item.destination">
                <div class="dest-card">
                  <div class="dest-img" v-if="item.destination.imageUrl">
                    <img :src="item.destination.imageUrl" :alt="item.destination.name"
                      @error="e => e.target.style.display='none'" />
                  </div>
                  <div class="dest-info">
                    <h4>{{ item.destination.name }}</h4>
                    <div class="dest-tags">
                      <span class="dest-city">{{ item.destination.province }}·{{ item.destination.city }}</span>
                      <el-tag size="small" effect="plain" v-if="item.destination.durationDays">
                        {{ item.destination.durationDays >= 1 ? '全天' : '半天' }}
                      </el-tag>
                    </div>
                    <p class="dest-price" v-if="item.destination.priceRange">门票：{{ item.destination.priceRange }}</p>
                    <p class="dest-open" v-if="item.destination.openTime">开放时间：{{ item.destination.openTime }}</p>
                    <p class="dest-trans" v-if="item.destination.transportation">交通：{{ item.destination.transportation }}</p>
                    <p v-if="item.description" class="desc">{{ item.description }}</p>
                    <p v-if="item.tip" class="tip">
                      <el-icon><InfoFilled /></el-icon> {{ item.tip }}
                    </p>
                    <!-- 游玩周边指南（从poiData解析） -->
                    <div v-if="parsePois(item.poiData)" class="inline-pois">
                      <el-divider>游玩周边指南</el-divider>
                      <el-row :gutter="12">
                        <el-col :span="8" v-if="parsePois(item.poiData).hotels?.length">
                          <div class="ip-title">酒店</div>
                          <div v-for="h in parsePois(item.poiData).hotels" :key="h.name" class="ip-item">
                            <div class="ip-name">{{ h.name }}</div>
                            <div class="ip-meta">
                              <span v-if="h.rating" class="ip-rating">{{ h.rating }}分</span>
                              <span v-if="h.distance" class="ip-dist">{{ formatDist(h.distance) }}</span>
                            </div>
                          </div>
                        </el-col>
                        <el-col :span="8" v-if="parsePois(item.poiData).restaurants?.length">
                          <div class="ip-title">餐饮</div>
                          <div v-for="r in parsePois(item.poiData).restaurants" :key="r.name" class="ip-item">
                            <div class="ip-name">{{ r.name }}</div>
                            <div class="ip-meta">
                              <span v-if="r.rating" class="ip-rating">{{ r.rating }}分</span>
                              <span v-if="r.distance" class="ip-dist">{{ formatDist(r.distance) }}</span>
                            </div>
                          </div>
                        </el-col>
                        <el-col :span="8" v-if="parsePois(item.poiData).transits?.length">
                          <div class="ip-title">交通</div>
                          <div v-for="t in parsePois(item.poiData).transits" :key="t.name" class="ip-item">
                            <div class="ip-name">{{ t.name }}</div>
                            <div class="ip-meta">
                              <span v-if="t.distance" class="ip-dist">{{ formatDist(t.distance) }}</span>
                            </div>
                          </div>
                        </el-col>
                      </el-row>
                    </div>
                  </div>
                </div>
              </template>
              <div v-else class="dest-card empty-card">
                <p><strong>景点 #{{ item.destinationId }}</strong></p>
                <p v-if="item.description">{{ item.description }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPlanDetail, exportPlan, toggleShare, deletePlan } from '../api/plan'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Share, Edit, Link, InfoFilled, ArrowLeft, Delete } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const plan = ref(null)
const days = ref({})
const loading = ref(false)
const exportLoading = ref(false)
const shareLoading = ref(false)
const delLoading = ref(false)

const currentUserId = computed(() => localStorage.getItem('userId'))
const isOwner = computed(() => plan.value && String(plan.value.userId) === String(currentUserId.value))

const prefLabels = { NATURE: '自然风光', HISTORY: '人文历史', FOOD: '美食之旅', ADVENTURE: '户外探险', RELAX: '休闲度假' }
function prefLabel(p) { return prefLabels[p] || p }

onMounted(async () => {
  loading.value = true
  try {
    const res = await getPlanDetail(route.params.id)
    plan.value = res.data?.plan
    days.value = res.data?.days || {}
  } catch (e) {
    ElMessage.error('加载行程详情失败')
  } finally {
    loading.value = false
  }
})

function formatDist(meters) {
  if (!meters) return ''
  const m = parseInt(meters)
  return m >= 1000 ? (m / 1000).toFixed(1) + 'km' : m + 'm'
}

function parsePois(poiData) {
  if (!poiData) return null
  try { return JSON.parse(poiData) } catch (e) { return null }
}

async function doExport() {
  exportLoading.value = true
  try {
    const res = await exportPlan(route.params.id)
    const text = res.data
    const blob = new Blob([text], { type: 'text/plain;charset=utf-8' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = (plan.value?.title || '行程') + '.txt'
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败')
  } finally {
    exportLoading.value = false
  }
}

async function doToggleShare() {
  shareLoading.value = true
  try {
    await toggleShare(route.params.id)
    plan.value.isPublic = plan.value.isPublic ? 0 : 1
    ElMessage.success(plan.value.isPublic ? '已公开分享' : '已取消分享')
  } catch (e) {
    ElMessage.error('操作失败')
  } finally {
    shareLoading.value = false
  }
}

async function doDelete() {
  try {
    await ElMessageBox.confirm('确定删除此行程？删除后不可恢复。', '确认删除', { type: 'warning' })
    delLoading.value = true
    await deletePlan(route.params.id)
    ElMessage.success('删除成功')
    router.push('/plan')
  } catch (e) {} finally {
    delLoading.value = false
  }
}

async function doCopyLink() {
  const url = window.location.origin + '/plan/detail/' + route.params.id
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('链接已复制到剪贴板')
  } catch {
    const input = document.createElement('input')
    input.value = url
    document.body.appendChild(input)
    input.select()
    document.execCommand('copy')
    document.body.removeChild(input)
    ElMessage.success('链接已复制')
  }
}
</script>

<style scoped>
.plan-detail { max-width: 860px; }
.back-row { margin-bottom: 12px; }
.detail-header { display: flex; justify-content: space-between; align-items: flex-start; flex-wrap: wrap; gap: 16px; }
.detail-header h1 { font-size: 24px; margin: 0; }
.plan-meta { display: flex; gap: 8px; align-items: center; margin-top: 10px; flex-wrap: wrap; }
.date-text { font-size: 13px; color: #909399; }
.header-actions { display: flex; gap: 8px; flex-wrap: wrap; }
.empty-state { padding: 40px 0; }
.day-section { margin-bottom: 24px; }
.timeline { position: relative; }
.timeline-item { margin-bottom: 12px; }
.timeline-content { flex: 1; min-width: 0; }
.dest-card { display: flex; gap: 14px; background: #fff; border-radius: 10px; padding: 14px; box-shadow: 0 1px 6px rgba(0,0,0,0.06); }
.empty-card { border: 1px dashed #ddd; }
.dest-img { width: 140px; height: 100px; flex-shrink: 0; border-radius: 6px; overflow: hidden; }
.dest-img img { width: 100%; height: 100%; object-fit: cover; }
.dest-info { flex: 1; min-width: 0; }
.dest-info h4 { font-size: 16px; margin: 0 0 6px 0; }
.dest-tags { display: flex; gap: 8px; align-items: center; margin-bottom: 4px; }
.dest-city { font-size: 12px; color: #909399; }
.dest-price, .dest-open, .dest-trans { font-size: 13px; color: #606266; margin: 2px 0; }
.desc { color: #606266; font-size: 14px; margin-top: 6px; }
.tip { color: #e6a23c; font-size: 13px; margin-top: 6px; display: flex; align-items: flex-start; gap: 4px; }
.inline-pois { margin-top: 10px; }
.ip-title { font-weight: 600; font-size: 13px; margin-bottom: 6px; color: #555; }
.ip-item { padding: 4px 0; border-bottom: 1px solid #f5f5f5; }
.ip-item:last-child { border-bottom: none; }
.ip-name { font-size: 13px; font-weight: 500; }
.ip-meta { display: flex; gap: 8px; font-size: 12px; }
.ip-rating { color: #e6a23c; font-weight: 600; }
.ip-dist { color: #909399; }
</style>
