<template>
  <div class="auth-container">
    <el-card class="auth-card">
      <h2 class="auth-title">注册账号</h2>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="0" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input v-model="form.nickname" placeholder="昵称" prefix-icon="UserFilled" />
        </el-form-item>
        <el-form-item prop="phone">
          <el-input v-model="form.phone" placeholder="手机号" prefix-icon="Phone">
            <template #append>
              <el-button :disabled="sending" style="width:120px" @click="sendCode">
                {{ sendBtnText }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="verifyCode">
          <el-input v-model="form.verifyCode" placeholder="验证码" prefix-icon="Key" />
        </el-form-item>
        <el-form-item prop="roleType">
          <el-select v-model="form.roleType" placeholder="选择角色" style="width:100%">
            <el-option label="游客" value="TOURIST" />
            <el-option label="向导（需审核）" value="GUIDE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%" @click="doRegister">注 册</el-button>
        </el-form-item>
      </el-form>
      <div class="auth-link">
        已有账号？<router-link to="/login">去登录</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { sendCodeApi } from '../api/auth'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const sending = ref(false)
const sendBtnText = ref('发送验证码')

const form = reactive({ username: '', password: '', nickname: '', phone: '', roleType: '', verifyCode: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ required: true, pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  verifyCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
  roleType: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

let countdownTimer = null
async function sendCode() {
  if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    ElMessage.warning('请先输入正确的手机号')
    return
  }
  sending.value = true
  try {
    await sendCodeApi(form.phone)
    ElMessage.success('验证码已发送')
    let s = 60
    sendBtnText.value = s + 's'
    countdownTimer = setInterval(() => {
      s--
      if (s <= 0) {
        clearInterval(countdownTimer)
        sending.value = false
        sendBtnText.value = '发送验证码'
      } else {
        sendBtnText.value = s + 's'
      }
    }, 1000)
  } catch (e) {
    sending.value = false
  }
}

async function doRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.register(form)
    ElMessage.success(form.roleType === 'TOURIST' ? '注册成功，请登录' : '注册成功，请等待管理员审核')
    router.push('/login')
  } catch (e) {} finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-container { display: flex; justify-content: center; align-items: center; min-height: 60vh; }
.auth-card { width: 420px; padding: 20px; }
.auth-title { text-align: center; margin-bottom: 30px; color: #303133; }
.auth-link { text-align: center; font-size: 14px; }
</style>
