<template>
  <div class="profile">
    <h2>个人中心</h2>
    <el-card style="margin-top:20px" v-loading="loading">
      <el-descriptions :column="2" border v-if="user">
        <el-descriptions-item label="用户名">{{ user.username }}</el-descriptions-item>
        <el-descriptions-item label="昵称">
          <template v-if="editingNick">
            <el-input v-model="newNickname" size="small" style="width:160px" />
            <el-button size="small" type="primary" style="margin-left:8px" :loading="saving" @click="saveNickname">保存</el-button>
            <el-button size="small" style="margin-left:4px" @click="editingNick = false">取消</el-button>
          </template>
          <template v-else>
            {{ user.nickname }}
            <el-button size="small" text type="primary" style="margin-left:8px" @click="startEditNick">修改</el-button>
          </template>
        </el-descriptions-item>
        <el-descriptions-item label="手机号">{{ user.phone || '未绑定' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ user.email || '未绑定' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="roleTypeMap[user.roleType]">{{ user.roleType }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="user.status === 1 ? 'success' : user.status === 0 ? 'warning' : 'danger'">
            {{ user.status === 1 ? '正常' : user.status === 0 ? '审核中' : '已禁用' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { updateNickname } from '../api/auth'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const user = ref(null)
const loading = ref(false)
const editingNick = ref(false)
const newNickname = ref('')
const saving = ref(false)
const roleTypeMap = { ADMIN: 'danger', GUIDE: 'warning', TOURIST: 'success' }

onMounted(async () => {
  loading.value = true
  try {
    await userStore.fetchUserInfo()
    user.value = userStore.userInfo
  } catch (e) {
    ElMessage.error('加载用户信息失败')
  } finally { loading.value = false }
})

function startEditNick() {
  newNickname.value = user.value.nickname || ''
  editingNick.value = true
}

async function saveNickname() {
  if (!newNickname.value.trim()) {
    ElMessage.warning('昵称不能为空')
    return
  }
  saving.value = true
  try {
    await updateNickname(newNickname.value.trim())
    user.value.nickname = newNickname.value.trim()
    userStore.userInfo.nickname = newNickname.value.trim()
    editingNick.value = false
    ElMessage.success('昵称已更新')
  } catch (e) {
    ElMessage.error('更新失败')
  } finally { saving.value = false }
}
</script>
