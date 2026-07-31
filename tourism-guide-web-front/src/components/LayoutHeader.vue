<template>
  <el-header class="site-header">
    <div class="header-inner">
      <router-link to="/" class="logo">旅游指南网</router-link>
      <el-menu :default-active="activeMenu" mode="horizontal" router class="nav-menu" :ellipsis="false">
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/destination">景点搜索</el-menu-item>
        <el-menu-item index="/guide">攻略社区</el-menu-item>
        <el-menu-item index="/plan">行程规划</el-menu-item>
        <el-menu-item index="/booking">向导预约</el-menu-item>
        <el-menu-item v-if="userStore.roleType === 'ADMIN'" index="/admin/dashboard">后台管理</el-menu-item>
      </el-menu>
      <div class="header-actions">
        <template v-if="userStore.token">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar || ''">
                {{ (userStore.userInfo?.nickname || '用')[0] }}
              </el-avatar>
              <span class="nickname">{{ userStore.userInfo?.nickname || '用户' }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="booking">我的预约</el-dropdown-item>
                <el-dropdown-item command="plan">我的行程</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" size="small" @click="$router.push('/login')">登录</el-button>
          <el-button size="small" @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </div>
  </el-header>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/destination')) return '/destination'
  if (path.startsWith('/guide')) return '/guide'
  if (path.startsWith('/plan')) return '/plan'
  if (path.startsWith('/booking')) return '/booking'
  return '/'
})

function handleCommand(cmd) {
  if (cmd === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/')
  } else if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'booking') {
    router.push('/booking?tab=booking')
  } else if (cmd === 'plan') {
    router.push('/plan?tab=my')
  }
}
</script>

<style scoped>
.site-header {
  background: #fff;
  border-bottom: 1px solid #eee;
  position: sticky;
  top: 0;
  z-index: 1000;
  padding: 0 20px;
  height: 60px;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  height: 100%;
}
.logo {
  font-size: 22px;
  font-weight: 700;
  color: #222;
  text-decoration: none;
  margin-right: 30px;
  white-space: nowrap;
  letter-spacing: 1px;
}
.nav-menu {
  flex: 1;
  border-bottom: none !important;
}
.nav-menu .el-menu-item {
  height: 60px;
  line-height: 60px;
  font-size: 15px;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}
.user-info:focus,
.user-info:focus-visible {
  outline: none;
}
.nickname {
  font-size: 14px;
  color: #333;
}
</style>
