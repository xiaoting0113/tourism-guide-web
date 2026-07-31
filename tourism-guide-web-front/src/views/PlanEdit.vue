<template>
  <div class="plan-edit">
    <h2>{{ isEdit ? '编辑行程' : '创建行程' }}</h2>
    <el-form :model="form" :rules="rules" ref="formRef" label-width="80px" style="max-width:860px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="如：我的行程" />
      </el-form-item>

      <el-divider />

      <el-card class="day-card">
        <template #header>
          <div class="day-header">
            <span class="day-title">行程</span>
            <span v-if="!isEdit" class="gen-hint">选择景点后可使用智能生成</span>
            <el-button size="small" class="gen-btn" :disabled="!form.dayList[0].destinationId"
              :loading="genLoading" @click="showNearby">
              {{ isEdit ? '重新勾选周边推荐地点' : '智能生成' }}
            </el-button>
          </div>
        </template>
        <el-form-item label="景点">
          <el-select v-model="form.dayList[0].destinationId" placeholder="选择景点" filterable clearable style="width:100%">
            <el-option v-for="d in destinations" :key="d.id" :label="d.name + ' — ' + d.city" :value="d.id">
              <span>{{ d.name }} — {{ d.city }}</span>
              <span class="duration-tag">{{ getDurationLabel(d.durationDays) }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.dayList[0].description" type="textarea" :rows="2" placeholder="该行程描述" />
        </el-form-item>
        <el-form-item label="小贴士">
          <el-input v-model="form.dayList[0].tip" />
        </el-form-item>

        <div v-if="form.dayList[0].externalPois" class="applied-pois">
          <el-divider />
          <div class="apl-title">已应用的周边推荐</div>
          <el-row :gutter="12">
            <el-col :span="8" v-if="form.dayList[0].externalPois.hotels?.length">
              <div class="apl-label">酒店</div>
              <div v-for="h in form.dayList[0].externalPois.hotels" :key="h.name" class="apl-item">
                <span class="apl-name">{{ h.name }}</span>
                <span v-if="h.distance" class="apl-dist">{{ fmtDist(h.distance) }}</span>
              </div>
            </el-col>
            <el-col :span="8" v-if="form.dayList[0].externalPois.restaurants?.length">
              <div class="apl-label">餐饮</div>
              <div v-for="r in form.dayList[0].externalPois.restaurants" :key="r.name" class="apl-item">
                <span class="apl-name">{{ r.name }}</span>
                <span v-if="r.distance" class="apl-dist">{{ fmtDist(r.distance) }}</span>
              </div>
            </el-col>
            <el-col :span="8" v-if="form.dayList[0].externalPois.transits?.length">
              <div class="apl-label">交通</div>
              <div v-for="t in form.dayList[0].externalPois.transits" :key="t.name" class="apl-item">
                <span class="apl-name">{{ t.name }}</span>
                <span v-if="t.distance" class="apl-dist">{{ fmtDist(t.distance) }}</span>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-card>

      <el-form-item style="margin-top:24px">
        <el-button type="primary" :loading="loading" @click="submit(true)">发 布</el-button>
        <el-button :loading="loading" @click="submit(false)">保 存</el-button>
        <el-button @click="$router.back()">取 消</el-button>
      </el-form-item>
    </el-form>

    <!-- 周边推荐预览弹窗 -->
    <el-dialog v-model="nearbyVisible" title="周边推荐" width="560px" :close-on-click-modal="false">
      <div v-if="previewAnchor" class="preview-header">
        <strong>{{ previewAnchor.name }}</strong>
        <span class="preview-city">{{ previewAnchor.province }}·{{ previewAnchor.city }}</span>
      </div>
      <el-divider />
      <div v-if="previewLoading" style="text-align:center;padding:30px">正在检索周边推荐...</div>
      <template v-else-if="previewPois">
        <el-row :gutter="12" class="pv-row">
          <el-col :span="8" v-if="previewPois.hotels && previewPois.hotels.length">
            <div class="pv-section">
              <div class="pv-title">酒店</div>
              <div v-for="h in previewPois.hotels" :key="h.name" class="pv-item">
                <el-checkbox v-model="h.checked" size="small" class="pv-check" />
                <div class="pv-info">
                  <div class="pv-name">{{ h.name }}</div>
                  <div class="pv-sub">
                    <span v-if="h.rating" class="pv-rating">{{ h.rating }}分</span>
                    <span v-if="h.distance" class="pv-dist">{{ fmtDist(h.distance) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </el-col>
          <el-col :span="8" v-if="previewPois.restaurants && previewPois.restaurants.length">
            <div class="pv-section">
              <div class="pv-title">餐饮</div>
              <div v-for="r in previewPois.restaurants" :key="r.name" class="pv-item">
                <el-checkbox v-model="r.checked" size="small" class="pv-check" />
                <div class="pv-info">
                  <div class="pv-name">{{ r.name }}</div>
                  <div class="pv-sub">
                    <span v-if="r.rating" class="pv-rating">{{ r.rating }}分</span>
                    <span v-if="r.distance" class="pv-dist">{{ fmtDist(r.distance) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </el-col>
          <el-col :span="8" v-if="previewPois.transits && previewPois.transits.length">
            <div class="pv-section">
              <div class="pv-title">交通</div>
              <div v-for="t in previewPois.transits" :key="t.name" class="pv-item">
                <el-checkbox v-model="t.checked" size="small" class="pv-check" />
                <div class="pv-info">
                  <div class="pv-name">{{ t.name }}</div>
                  <div class="pv-sub">
                    <span v-if="t.distance" class="pv-dist">{{ fmtDist(t.distance) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
        <div v-if="previewEmpty" class="pv-empty">暂无周边推荐数据</div>
      </template>
      <template #footer>
        <el-button @click="nearbyVisible = false">取消</el-button>
        <el-button type="primary" :loading="genSaveLoading" @click="doApplyPois">应用到行程</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { savePlan, updatePlan, getPlanDetail, previewNearby } from '../api/plan'
import { getDestinationList } from '../api/destination'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const isEdit = ref(!!route.params.id)
const destinations = ref([])
const formRef = ref(null)

const form = reactive({
  title: '',
  dayList: [{ dayNumber: 1, destinationId: null, description: '', tip: '', sortOrder: 1 }]
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

// 预览弹窗状态
const nearbyVisible = ref(false)
const previewLoading = ref(false)
const genSaveLoading = ref(false)
const previewAnchor = ref(null)
const previewPois = ref(null)
const previewEmpty = ref(false)
const genLoading = ref(false)
const genDestId = ref(null)

function getDurationLabel(days) {
  if (!days) return '半天'
  return days >= 1 ? '全天' : '半天'
}

function fmtDist(meters) {
  if (!meters) return ''
  const m = parseInt(meters)
  return m >= 1000 ? (m / 1000).toFixed(1) + 'km' : m + 'm'
}

onMounted(async () => {
  try {
    const res = await getDestinationList({ page: 1, size: 200 })
    destinations.value = res.data?.records || []
  } catch (e) {
    ElMessage.error('加载景点列表失败')
  }

  if (route.params.id) {
    try {
      const res = await getPlanDetail(route.params.id)
      const p = res.data?.plan
      if (p) {
        form.title = p.title
      }
      const daysMap = res.data?.days || {}
      const firstDay = Object.values(daysMap)[0]
      if (firstDay && firstDay.length > 0) {
        const item = firstDay[0]
        let externalPois = null
        try { if (item?.poiData) externalPois = JSON.parse(item.poiData) } catch (e) {}
        form.dayList[0] = {
          dayNumber: 1,
          destinationId: item?.destinationId || null,
          description: item?.description || '',
          tip: item?.tip || '',
          sortOrder: 1,
          externalPois,
          anchor: null
        }
      }
    } catch (e) {
      ElMessage.error('加载行程数据失败')
    }
  }
})

async function showNearby() {
  const day = form.dayList[0]
  if (!day.destinationId) return
  genLoading.value = true
  genDestId.value = day.destinationId
  nearbyVisible.value = true
  previewLoading.value = true
  previewAnchor.value = destinations.value.find(d => d.id === day.destinationId) || null
  previewPois.value = null
  previewEmpty.value = false
  try {
    const res = await previewNearby(day.destinationId)
    const pois = res.data?.externalPois
    if (pois && (pois.hotels?.length || pois.restaurants?.length || pois.transits?.length)) {
      // 标记已勾选：新获取的全部默认勾选，已有保存的则恢复勾选状态
      const savedNames = new Set()
      if (day.externalPois) {
        ['hotels', 'restaurants', 'transits'].forEach(cat => {
          (day.externalPois[cat] || []).forEach(p => savedNames.add(p.name))
        })
      }
      ['hotels', 'restaurants', 'transits'].forEach(cat => {
        (pois[cat] || []).forEach(p => {
          p.checked = savedNames.has(p.name)
        })
      })
      previewPois.value = pois
    } else {
      previewEmpty.value = true
    }
  } catch (e) {
    previewEmpty.value = true
  } finally {
    previewLoading.value = false
    genLoading.value = false
  }
}

function doApplyPois() {
  const pois = previewPois.value
  if (!pois) {
    form.dayList[0].externalPois = null
    nearbyVisible.value = false
    return
  }
  // 只保留勾选的POI
  const checked = {}
  let hasChecked = false
  ;['hotels', 'restaurants', 'transits'].forEach(cat => {
    const filtered = (pois[cat] || []).filter(p => p.checked)
    if (filtered.length) {
      checked[cat] = filtered.map(p => ({ name: p.name, distance: p.distance, rating: p.rating, address: p.address }))
      hasChecked = true
    }
  })
  form.dayList[0].externalPois = hasChecked ? checked : null
  form.dayList[0].anchor = previewAnchor.value || null
  nearbyVisible.value = false
  ElMessage.success('已应用周边推荐到当前行程')
}

async function submit(publish) {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const data = {
      title: form.title,
      days: 1,
      isPublic: publish ? 1 : 0,
      dayList: form.dayList.map(d => ({
        ...d,
        poiData: d.externalPois ? JSON.stringify(d.externalPois) : null
      }))
    }
    let result
    if (isEdit.value) {
      result = await updatePlan(route.params.id, data)
    } else {
      result = await savePlan(data)
    }
    ElMessage.success(publish ? '发布成功' : '保存成功')
    const planId = result.data?.id || route.params.id
    router.push('/plan/detail/' + planId)
  } catch (e) {
    ElMessage.error('保存失败，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.plan-edit h2 { font-size: 22px; margin-bottom: 24px; }
.day-card { margin-bottom: 16px; background: #fafafa; border: 1px solid #eee; }
.day-header { display: flex; justify-content: space-between; align-items: center; }
.day-title { font-weight: 600; font-size: 15px; color: #222; }
.gen-hint { font-size: 12px; color: #c0c4cc; }
.gen-btn { background: #222; border-color: #222; color: #fff; }
.gen-btn:hover { background: #444; border-color: #444; color: #fff; }
.gen-btn.is-disabled { background: #ccc; border-color: #ccc; }
.duration-tag { float: right; color: #909399; font-size: 12px; }
.preview-header { font-size: 15px; }
.preview-city { font-size: 13px; color: #909399; margin-left: 10px; }
.pv-row { align-items: stretch; }
.pv-section { margin-bottom: 10px; }
.pv-title { font-weight: 600; font-size: 13px; margin-bottom: 6px; color: #555; }
.pv-item { display: flex; gap: 6px; align-items: flex-start; padding: 6px 8px; border-bottom: 1px solid #f5f5f5; min-height: 0; }
.pv-item:last-child { border-bottom: none; }
.pv-check { flex-shrink: 0; margin-top: 1px; }
.pv-info { flex: 1; min-width: 0; }
.pv-name { font-size: 13px; font-weight: 500; line-height: 1.5; word-wrap: break-word; white-space: normal; overflow-wrap: break-word; }
.pv-sub { display: flex; gap: 8px; font-size: 12px; margin-top: 2px; }
.pv-rating { color: #e6a23c; font-weight: 600; }
.pv-dist { color: #909399; }
.pv-empty { text-align: center; color: #909399; padding: 20px; }
.applied-pois { margin-top: 4px; }
.apl-title { font-weight: 600; font-size: 14px; margin-bottom: 8px; color: #555; }
.apl-label { font-weight: 600; font-size: 12px; color: #888; margin-bottom: 4px; }
.apl-item { font-size: 13px; padding: 4px 0; }
.apl-name { color: #333; display: block; line-height: 1.5; word-wrap: break-word; white-space: normal; overflow-wrap: break-word; }
.apl-dist { color: #909399; font-size: 12px; display: block; margin-top: 1px; }
</style>
