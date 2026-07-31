<template>
  <div>
    <AdminNav />
    <h2>用户管理</h2>
    <el-table :data="users" style="width:100%;margin-top:20px" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="nickname" label="昵称" width="150" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="roleType" label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.roleType === 'ADMIN' ? 'danger' : row.roleType === 'GUIDE' ? 'warning' : row.roleType === 'MERCHANT' ? 'primary' : 'success'">
            {{ row.roleType }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : row.status === 0 ? 'warning' : 'danger'">
            {{ row.status === 1 ? '正常' : row.status === 0 ? '审核中' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="220">
        <template #default="{ row }">
          <template v-if="row.roleType === 'MERCHANT' && row.status === 0">
            <el-button size="small" type="success" @click="doAuditMerchant(row.id, 1)">通过</el-button>
            <el-button size="small" type="danger" @click="doAuditMerchant(row.id, 2)">拒绝</el-button>
          </template>
          <template v-else>
            <el-button v-if="row.status === 0" size="small" type="success" @click="updateStatus(row.id, 1)">通过</el-button>
            <el-button v-if="row.status !== 2" size="small" type="danger" @click="updateStatus(row.id, 2)">禁用</el-button>
            <el-button v-if="row.status === 2" size="small" type="primary" @click="updateStatus(row.id, 1)">启用</el-button>
          </template>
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
import { getUsers, updateUserStatus, auditMerchant } from '../../api/admin'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const users = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)

onMounted(() => fetch())

async function fetch() {
  loading.value = true
  try {
    const res = await getUsers({ page: page.value, size: size.value })
    users.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { ElMessage.error('加载用户列表失败') } finally { loading.value = false }
}

async function doAuditMerchant(userId, status) {
  try {
    await auditMerchant(userId, status)
    ElMessage.success(status === 1 ? '已通过审核' : '已拒绝')
    fetch()
  } catch (e) { ElMessage.error('操作失败') }
}

async function updateStatus(userId, status) {
  try {
    await updateUserStatus(userId, status)
    ElMessage.success('操作成功')
    fetch()
  } catch (e) { ElMessage.error('操作失败') }
}
</script>
