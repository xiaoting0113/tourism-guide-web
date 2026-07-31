<template>
  <el-menu :default-active="active" mode="horizontal" router style="margin-bottom:20px">
    <el-menu-item index="/admin/dashboard">数据面板</el-menu-item>
    <el-menu-item index="/admin/users">用户管理</el-menu-item>
    <el-menu-item index="/admin/guides">攻略审核</el-menu-item>
    <el-menu-item index="/admin/bookings">预约管理</el-menu-item>
    <el-menu-item index="/admin/destinations">景点管理</el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
const route = useRoute()
const active = computed(() => route.path)
</script>
