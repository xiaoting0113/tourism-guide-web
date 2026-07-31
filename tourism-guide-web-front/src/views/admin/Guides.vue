<template>
  <div>
    <AdminNav />
    <h2>攻略审核</h2>
    <el-table :data="guides" style="width:100%;margin-top:20px" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="标题" show-overflow-tooltip>
        <template #default="{ row }">
          <el-link type="primary" @click="$router.push('/guide/' + row.id + '?from=/admin/guides')">
            {{ row.title }}
          </el-link>
        </template>
      </el-table-column>
      <el-table-column prop="tags" label="标签" width="150" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : row.status === 0 ? 'info' : 'warning'">
            {{ row.status === 1 ? '已发布' : row.status === 0 ? '草稿' : '审核中' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button v-if="row.status !== 1" size="small" type="success" @click="audit(row.id, 1)">通过</el-button>
          <el-button v-if="row.status === 1" size="small" type="danger" @click="audit(row.id, 2)">下架</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:20px;text-align:center" background layout="prev,pager,next"
      :total="total" :page-size="size" v-model:current-page="page" @current-change="fetch" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import AdminNav from '../../components/AdminNav.vue'
import { getAdminGuides, auditGuide } from '../../api/admin'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const guides = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)

onMounted(() => fetch())

async function fetch() {
  loading.value = true
  try {
    const res = await getAdminGuides({ page: page.value, size: size.value })
    guides.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { ElMessage.error('加载攻略列表失败') } finally { loading.value = false }
}

async function audit(id, status) {
  try { await auditGuide(id, status); ElMessage.success('操作成功'); fetch() } catch (e) { ElMessage.error('操作失败') }
}
</script>
