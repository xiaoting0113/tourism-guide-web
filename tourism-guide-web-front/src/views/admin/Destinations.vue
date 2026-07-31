<template>
  <div>
    <AdminNav />
    <div style="display:flex;justify-content:space-between;align-items:center">
      <h2>景点管理</h2>
      <el-button type="primary" @click="showAdd">新增景点</el-button>
    </div>
    <el-table :data="destinations" style="width:100%;margin-top:20px" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="名称" width="180" />
      <el-table-column prop="city" label="城市" width="100" />
      <el-table-column prop="priceRange" label="价格" width="100" />
      <el-table-column prop="viewCount" label="浏览量" width="80" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="showEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="doDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:20px;text-align:center" background layout="prev,pager,next"
      :total="total" :page-size="size" v-model:current-page="page" @current-change="fetch" />

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑景点' : '新增景点'" width="660px">
      <!-- 高德自动填充 -->
      <el-alert v-if="!editingId" title="输入关键词搜索高德地图自动填充信息" type="info" :closable="false" style="margin-bottom:12px" />
      <div v-if="!editingId" style="display:flex;gap:10px;margin-bottom:16px">
        <el-input v-model="amapKeyword" placeholder="搜索高德地图景点..." size="small" @keyup.enter="searchAmap" />
        <el-input v-model="amapCity" placeholder="城市（可选）" size="small" style="width:140px" />
        <el-button size="small" type="primary" :loading="amapLoading" @click="searchAmap">搜索</el-button>
      </div>
      <div v-if="amapResults.length" style="margin-bottom:16px;max-height:200px;overflow-y:auto;border:1px solid #ebeef5;border-radius:4px">
        <div v-for="poi in amapResults" :key="poi.id" style="padding:8px 12px;cursor:pointer;border-bottom:1px solid #f0f0f0;display:flex;justify-content:space-between;align-items:center"
          @click="fillFromAmap(poi)">
          <div>
            <div style="font-size:14px;font-weight:500">{{ poi.name }}</div>
            <div style="font-size:12px;color:#909399">{{ poi.address }}</div>
          </div>
          <el-button size="small" type="primary" text>填充</el-button>
        </div>
      </div>

      <el-form :model="form" :rules="rules" ref="dialogFormRef" label-width="80px">
        <el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="省份"><el-input v-model="form.province" /></el-form-item>
        <el-form-item label="城市" prop="city"><el-input v-model="form.city" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="分类ID"><el-input v-model="form.categoryId" /></el-form-item>
        <el-form-item label="价格"><el-input v-model="form.priceRange" placeholder="如：60元" /></el-form-item>
        <el-form-item label="经度"><el-input v-model="form.longitude" /></el-form-item>
        <el-form-item label="纬度"><el-input v-model="form.latitude" /></el-form-item>
        <el-form-item label="图片URL"><el-input v-model="form.imageUrl" /></el-form-item>
        <el-form-item label="开放时间"><el-input v-model="form.openTime" /></el-form-item>
        <el-form-item label="门票信息"><el-input v-model="form.ticketInfo" placeholder="如：60元（学生半价）" /></el-form-item>
        <el-form-item label="交通方式"><el-input v-model="form.transportation" placeholder="如：地铁1号线直达，公交5路/10路" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="小贴士"><el-input v-model="form.tips" placeholder="如：建议游玩3小时，周一闭馆" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saveLoading" @click="doSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import AdminNav from '../../components/AdminNav.vue'
import { getDestinationList } from '../../api/destination'
import { saveDestination, deleteDestination, searchAmapPoi, getAmapPoiDetail } from '../../api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const destinations = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const dialogVisible = ref(false)
const editingId = ref(null)
const saveLoading = ref(false)
const dialogFormRef = ref(null)
const amapKeyword = ref('')
const amapCity = ref('')
const amapLoading = ref(false)
const amapResults = ref([])
const form = reactive({ name: '', description: '', province: '', city: '', address: '', categoryId: '', priceRange: '', longitude: '', latitude: '', imageUrl: '', openTime: '', ticketInfo: '', transportation: '', tips: '' })
const rules = {
  name: [{ required: true, message: '请输入景点名称', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }]
}

onMounted(() => fetch())

async function fetch() {
  loading.value = true
  try {
    const res = await getDestinationList({ page: page.value, size: size.value })
    destinations.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { ElMessage.error('加载景点列表失败') } finally { loading.value = false }
}

function showAdd() {
  editingId.value = null
  Object.keys(form).forEach(k => form[k] = '')
  amapKeyword.value = ''
  amapCity.value = ''
  amapResults.value = []
  dialogVisible.value = true
}

async function searchAmap() {
  if (!amapKeyword.value.trim()) return ElMessage.warning('请输入搜索关键词')
  amapLoading.value = true
  try {
    const res = await searchAmapPoi({ keyword: amapKeyword.value, city: amapCity.value || undefined })
    amapResults.value = res.data || []
    if (!amapResults.value.length) ElMessage.info('未找到结果')
  } catch (e) {
    ElMessage.error('搜索失败')
  } finally { amapLoading.value = false }
}

async function fillFromAmap(poi) {
  // 先用搜索结果填充基本信息
  form.name = poi.name || ''
  form.address = poi.address || ''
  form.city = poi.city || ''
  form.province = poi.province || ''
  if (poi.longitude) form.longitude = String(poi.longitude)
  if (poi.latitude) form.latitude = String(poi.latitude)
  if (poi.openTime) form.openTime = poi.openTime
  if (poi.cost) form.priceRange = poi.cost
  // 尝试获取详情
  if (poi.id) {
    try {
      const res = await getAmapPoiDetail(poi.id)
      const detail = res.data || {}
      if (detail.description) form.description = detail.description
      if (detail.ticketInfo) form.ticketInfo = detail.ticketInfo
      if (detail.imageUrl) form.imageUrl = detail.imageUrl
    } catch (e) {}
  }
  amapResults.value = []
  ElMessage.success('已自动填充信息')
}

function showEdit(row) {
  editingId.value = row.id
  Object.assign(form, row)
  dialogVisible.value = true
}

async function doSave() {
  const valid = await dialogFormRef.value.validate().catch(() => false)
  if (!valid) return
  saveLoading.value = true
  try {
    await saveDestination({ ...form, id: editingId.value })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetch()
  } catch (e) { ElMessage.error('保存失败') } finally { saveLoading.value = false }
}

async function doDelete(id) {
  try {
    await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
    await deleteDestination(id)
    ElMessage.success('已删除')
    fetch()
  } catch (e) {}
}
</script>
