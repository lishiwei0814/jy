<template>
  <el-container class="layout-container">
    <el-aside width="200px" class="aside">
      <div class="logo">智慧渔场</div>
      <el-menu :default-active="$route.path" router background-color="#176f66" text-color="#fff" active-text-color="#ffd04b">
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <span>总览仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/pond">
          <el-icon><House /></el-icon>
          <span>塘口管理</span>
        </el-menu-item>
        <el-menu-item index="/water">
          <el-icon><HotWater /></el-icon>
          <span>水质监测</span>
        </el-menu-item>
        <el-menu-item index="/device">
          <el-icon><Cpu /></el-icon>
          <span>设备管理</span>
        </el-menu-item>
        <el-menu-item index="/alert">
          <el-icon><Bell /></el-icon>
          <span>预警中心</span>
        </el-menu-item>
        <el-menu-item index="/production">
          <el-icon><Document /></el-icon>
          <span>生产管理</span>
        </el-menu-item>
        <el-menu-item index="/trace">
          <el-icon><Link /></el-icon>
          <span>产品追溯</span>
        </el-menu-item>
        <el-menu-item index="/financial">
          <el-icon><Money /></el-icon>
          <span>财务分析</span>
        </el-menu-item>
        <el-menu-item v-if="userStore.user?.role === 'admin'" index="/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="page-title">{{ title }}</span>
        <div class="header-right">
          <el-badge v-if="alertCount > 0" :value="alertCount" class="item">
            <el-icon><Bell /></el-icon>
          </el-badge>
          <span class="user-name">{{ userStore.user?.realName || '管理员' }}</span>
          <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Bell, Cpu, Document, HotWater, House, Link, Money, Odometer, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getPendingCount } from '@/api/alert'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const alertCount = ref(0)
let ws = null

const title = computed(() => route.meta?.title || '总览仪表盘')

const loadPendingCount = async () => {
  try {
    const res = await getPendingCount()
    if (res.code === 200) {
      alertCount.value = res.data || 0
    }
  } catch (e) {
    console.error('加载预警数量失败', e)
  }
}

onMounted(() => {
  loadPendingCount()
  ws = new WebSocket(`${location.protocol === 'https:' ? 'wss' : 'ws'}://${location.host}/ws/alert`)
  ws.onmessage = event => {
    alertCount.value += 1
    ElMessage.warning(`新预警 ${event.data}`)
  }
})

onUnmounted(() => {
  if (ws) ws.close()
})

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出')
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.aside {
  background-color: #176f66;
  overflow-y: auto;
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 20px;
  font-weight: bold;
}

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e6e6e6;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-name {
  margin: 0 15px;
}
</style>
