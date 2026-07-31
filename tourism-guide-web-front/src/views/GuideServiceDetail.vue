<template>
  <div class="guide-detail" v-loading="loading">
    <div class="back-row">
      <el-button text @click="$router.back()"><el-icon><ArrowLeft /></el-icon> 返回</el-button>
    </div>
    <template v-if="guide">
      <!-- 向导信息 -->
      <div class="guide-profile">
        <el-avatar :size="80" :src="guide.guideAvatar">{{ (guide.guideName || '向')[0] }}</el-avatar>
        <h2>{{ guide.guideName }}</h2>
        <div class="profile-tags">
          <span v-if="guide.areas" class="p-tag">服务景点：{{ guide.areas }}</span>
          <span v-if="guide.languages" class="p-tag">擅长语言：{{ fmtLangs(guide.languages) }}</span>
        </div>
      </div>

      <!-- 用户评价 -->
      <div class="review-section">
        <el-divider>用户评价 ({{ reviews.length }})</el-divider>
        <div v-for="r in reviews" :key="r.id" class="review-item">
          <div v-if="editingId !== r.id" class="review-display">
            <div class="review-header">
              <span class="review-user">{{ r.userName }}</span>
              <span class="review-stars">{{ '★'.repeat(r.rating) }}{{ '☆'.repeat(5 - r.rating) }}</span>
              <span class="review-time">{{ r.createTime || '' }}</span>
            </div>
            <p class="review-content">{{ r.content }}</p>
            <div v-if="canEdit(r) || canDelete(r)" class="review-actions">
              <el-button v-if="canEdit(r)" size="small" type="info" @click="startEdit(r)">编辑</el-button>
              <el-button v-if="canDelete(r)" size="small" type="danger" @click="doDelete(r.id)">删除</el-button>
            </div>
          </div>
          <div v-else class="review-edit">
            <div class="edit-rating">
              <span v-for="s in 5" :key="s" class="star-btn" @click="editRating = s" :style="{ color: s <= editRating ? '#f0a040' : '#c0c4cc', cursor: 'pointer' }">{{ s <= editRating ? '★' : '☆' }}</span>
            </div>
            <el-input v-model="editContent" type="textarea" :rows="2" />
            <div class="edit-actions">
              <el-button size="small" @click="cancelEdit">取消</el-button>
              <el-button size="small" type="primary" @click="doUpdate">保存</el-button>
            </div>
          </div>
        </div>
        <div v-if="!reviews.length" style="color:#c0c4cc;text-align:center;padding:20px">暂无评价</div>
      </div>

      <el-divider>导游线路 ({{ services.length }})</el-divider>

      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :lg="8" v-for="svc in services" :key="svc.id" style="margin-bottom:20px">
          <el-card shadow="hover" class="svc-card">
            <h4>{{ svc.title }}</h4>
            <p class="svc-dest" v-if="svc.destinationName">景点：{{ svc.destinationName }}</p>
            <p class="svc-lang" v-if="svc.languages">语言：{{ fmtLangs(svc.languages) }}</p>
            <p class="svc-price">&yen;{{ svc.price }}/人 · {{ svc.durationHours }}小时</p>
            <p class="svc-desc">{{ svc.description }}</p>
            <el-button type="warning" size="small" style="margin-top:10px" @click="showDetail(svc)">查看详情</el-button>
            <el-button type="primary" size="small" style="margin-top:10px;margin-left:8px" @click="openBook(svc)">预约</el-button>
          </el-card>
        </el-col>
      </el-row>

      <!-- 服务详情弹窗 -->
      <el-dialog v-model="detailVisible" title="服务详情" width="500px">
        <template v-if="detailSvc">
          <h3>{{ detailSvc.title }}</h3>
          <el-descriptions :column="1" border style="margin:16px 0">
            <el-descriptions-item label="景点">{{ detailSvc.destinationName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="语言">{{ fmtLangs(detailSvc.languages) || '-' }}</el-descriptions-item>
            <el-descriptions-item label="费用">&yen;{{ detailSvc.price }}/人</el-descriptions-item>
            <el-descriptions-item label="时长">{{ detailSvc.durationHours }}小时</el-descriptions-item>
            <el-descriptions-item label="最多人数">{{ detailSvc.maxPeople || 3 }}人</el-descriptions-item>
          </el-descriptions>
          <div class="detail-desc">
            <h4>服务介绍</h4>
            <p>{{ detailSvc.description }}</p>
          </div>
        </template>
      </el-dialog>

      <!-- 预约弹窗 -->
      <el-dialog v-model="bookVisible" title="预约向导" width="440px" :close-on-click-modal="false">
        <div class="book-svc-title" v-if="bookSvc">{{ bookSvc.title }}</div>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
          <el-form-item label="预约日期" prop="bookingDate">
            <el-date-picker v-model="form.bookingDate" type="date" placeholder="选择日期"
              :disabled-date="disabledDate" value-format="YYYY-MM-DD" style="width:100%" />
          </el-form-item>
          <el-form-item label="出行人数" prop="peopleCount">
            <el-input-number v-model="form.peopleCount" :min="1" :max="3" />
            <span class="hint">&nbsp;最多3人</span>
          </el-form-item>
          <el-form-item label="联系人" prop="contactName">
            <el-input v-model="form.contactName" placeholder="您的姓名" />
          </el-form-item>
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="form.contactPhone" placeholder="手机号码" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="特殊需求（选填）" />
          </el-form-item>
          <el-form-item>
            <p class="price-total" v-if="form.peopleCount && bookSvc">
              预计费用：&yen;{{ (bookSvc.price * form.peopleCount).toFixed(2) }}
            </p>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="bookVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="doSubmit">提交预约</el-button>
        </template>
      </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getGuideServices, getGuides, createBooking, getGuideReviews } from '../api/booking'
import { updateReview, deleteReview } from '../api/review'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'

const langMap = { 'English': '英语', '日本語': '日语', 'Français': '法语', '中文': '中文' }
function fmtLangs(s) {
  if (!s) return ''
  return s.split(/[,，、]\s*/).map(w => langMap[w.trim()] || w.trim()).filter(Boolean).join('、')
}

const route = useRoute()
const router = useRouter()
const guide = ref(null)
const services = ref([])
const reviews = ref([])
const loading = ref(false)

const bookVisible = ref(false)
const bookSvc = ref(null)
const detailVisible = ref(false)
const detailSvc = ref(null)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({
  bookingDate: '',
  peopleCount: 1,
  contactName: '',
  contactPhone: '',
  remark: ''
})
const rules = {
  bookingDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  peopleCount: [{ required: true, message: '请选择人数', trigger: 'change' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

function parseDates(str) {
  if (!str) return new Set()
  try { return new Set(JSON.parse(str)) } catch (e) { return new Set() }
}
function formatDate(d) {
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
}
function disabledDate(time) {
  if (time.getTime() < Date.now() - 86400000) return true
  if (!bookSvc.value?.availableDates) return false
  return !parseDates(bookSvc.value.availableDates).has(formatDate(time))
}

onMounted(async () => {
  loading.value = true
  try {
    const uid = route.params.userId
    const [gRes, sRes] = await Promise.all([
      getGuides(),
      getGuideServices({ userId: uid })
    ])
    guide.value = (gRes.data || []).find(g => String(g.userId) === String(uid)) || null
    services.value = sRes.data || []
    try {
      const rRes = await getGuideReviews(uid)
      reviews.value = rRes.data || []
    } catch (e) {}
  } catch (e) {
    ElMessage.error('加载失败')
  } finally { loading.value = false }
})

const currentUserId = localStorage.getItem('userId')
const isAdmin = localStorage.getItem('roleType') === 'ADMIN'
const editingId = ref(null)

function canEdit(r) {
  return currentUserId && String(r.userId) === String(currentUserId)
}

function canDelete(r) {
  return isAdmin || (currentUserId && String(r.userId) === String(currentUserId))
}
const editRating = ref(5)
const editContent = ref('')

function startEdit(r) {
  editingId.value = r.id
  editRating.value = r.rating
  editContent.value = r.content
}

function cancelEdit() {
  editingId.value = null
}

async function doUpdate() {
  if (!editContent.value.trim()) return ElMessage.warning('评价内容不能为空')
  try {
    await updateReview(editingId.value, editRating.value, editContent.value)
    ElMessage.success('修改成功')
    const idx = reviews.value.findIndex(r => r.id === editingId.value)
    if (idx >= 0) {
      reviews.value[idx].rating = editRating.value
      reviews.value[idx].content = editContent.value
    }
    editingId.value = null
  } catch (e) {
    ElMessage.error('修改失败')
  }
}

async function doDelete(id) {
  try {
    await ElMessageBox.confirm('确认删除这条评价？', '提示', { type: 'warning' })
    await deleteReview(id)
    ElMessage.success('已删除')
    reviews.value = reviews.value.filter(r => r.id !== id)
  } catch (e) {}
}

function showDetail(svc) {
  detailSvc.value = svc
  detailVisible.value = true
}

function openBook(svc) {
  bookSvc.value = svc
  form.bookingDate = ''
  form.peopleCount = 1
  form.contactName = ''
  form.contactPhone = ''
  form.remark = ''
  bookVisible.value = true
}

async function doSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createBooking({
      serviceId: bookSvc.value.id,
      bookingDate: form.bookingDate,
      peopleCount: form.peopleCount,
      contactName: form.contactName,
      contactPhone: form.contactPhone,
      remark: form.remark
    })
    ElMessage.success('预约已提交，等待向导确认')
    bookVisible.value = false
  } catch (e) {
    ElMessage.error('预约失败，请重试')
  } finally { submitting.value = false }
}
</script>

<style scoped>
.back-row { margin-bottom: 12px; }
.guide-profile { text-align: center; padding: 20px 0; }
.guide-profile h2 { font-size: 24px; margin: 12px 0 8px; }
.profile-tags { display: flex; justify-content: center; gap: 16px; flex-wrap: wrap; }
.p-tag { font-size: 13px; color: #909399; }
.svc-card h4 { font-size: 15px; margin-bottom: 6px; }
.svc-dest, .svc-lang { font-size: 13px; color: #555; margin-bottom: 3px; }
.svc-price { font-size: 16px; font-weight: 700; color: #e6a23c; margin-bottom: 2px; }
.svc-pricing { font-size: 12px; color: #c0c4cc; margin-bottom: 4px; }
.svc-desc { font-size: 13px; color: #909399; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.hint { font-size: 12px; color: #909399; }
.book-svc-title { font-weight: 600; font-size: 15px; margin-bottom: 16px; color: #333; }
.price-total { font-size: 18px; font-weight: 700; color: #e6a23c; }
.review-section { margin-bottom: 10px; }
.review-item { padding: 10px 0; border-bottom: 1px solid #f5f5f5; }
.review-header { display: flex; gap: 12px; align-items: center; font-size: 13px; }
.review-user { font-weight: 600; color: #333; }
.review-stars { color: #f0a040; }
.review-time { color: #c0c4cc; margin-left: auto; }
.review-content { font-size: 14px; color: #555; margin-top: 6px; line-height: 1.6; }
.review-actions { margin-top: 6px; }
.edit-rating { margin-bottom: 8px; font-size: 20px; user-select: none; }
.star-btn { margin-right: 2px; }
.review-edit { padding: 8px 0; }
.edit-actions { margin-top: 8px; display: flex; gap: 8px; }
.detail-desc h4 { font-size: 15px; margin-bottom: 8px; }
.detail-desc p { font-size: 14px; color: #606266; line-height: 1.8; }
</style>
