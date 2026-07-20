<!-- views/mobile/LayoutMobile.vue -->
<template>
  <div class="mobile-container">
    <!-- 顶部导航 -->
    <header class="mobile-header">
      <div class="header-left" @click="toggleMenu">
        <el-icon><Menu /></el-icon>
      </div>
      <div class="header-title">{{ pageTitle }}</div>
      <div class="header-right" @click="goToProfile">
        <el-avatar :size="32" :src="userAvatar" />
      </div>
    </header>

    <!-- 主内容 -->
    <div class="mobile-content">
      <router-view v-slot="{ Component }">
        <keep-alive>
          <component :is="Component" />
        </keep-alive>
      </router-view>
    </div>

    <!-- 底部导航 -->
    <nav class="mobile-tabbar">
      <div
          v-for="item in tabItems"
          :key="item.path"
          class="tab-item"
          :class="{ active: currentPath === item.path }"
          @click="navigateTo(item.path)"
      >
        <el-icon><component :is="item.icon" /></el-icon>
        <span>{{ item.label }}</span>
      </div>
    </nav>

    <!-- 侧滑菜单 -->
    <el-drawer v-model="showMenu" direction="ltr" size="260px" title="菜单">
      <el-menu>
        <el-menu-item v-for="item in menuItems" :key="item.path" @click="navigateTo(item.path)">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  Menu, Odometer, House, HotWater, Bell, Monitor, User
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const showMenu = ref(false)
const userAvatar = ref('https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')

const pageTitle = computed(() => {
  const map = {
    '/mobile/dashboard': '智慧渔场',
    '/mobile/pond': '塘口管理',
    '/mobile/water': '水质监测',
    '/mobile/alert': '预警中心',
    '/mobile/device': '设备控制',
    '/mobile/profile': '个人中心'
  }
  return map[route.path] || '智慧渔场'
})

const currentPath = computed(() => route.path)

const tabItems = [
  { path: '/mobile/dashboard', label: '总览', icon: Odometer },
  { path: '/mobile/pond', label: '塘口', icon: House },
  { path: '/mobile/water', label: '水质', icon: HotWater },
  { path: '/mobile/alert', label: '预警', icon: Bell },
  { path: '/mobile/device', label: '设备', icon: Monitor }
]

const menuItems = [
  ...tabItems,
  { path: '/mobile/profile', label: '个人中心', icon: User }
]

const toggleMenu = () => {
  showMenu.value = !showMenu.value
}

const navigateTo = (path) => {
  router.push(path)
  showMenu.value = false
}

const goToProfile = () => {
  router.push('/mobile/profile')
}
</script>

<style scoped>
.mobile-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f6fa;
}

.mobile-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, #1a8a7a, #0d5e4a);
  color: #fff;
  flex-shrink: 0;
}

.header-left, .header-right {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  cursor: pointer;
}

.header-title {
  font-size: 18px;
  font-weight: bold;
}

.mobile-content {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  padding-bottom: 70px;
}

.mobile-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-around;
  align-items: center;
  height: 56px;
  background: #fff;
  border-top: 1px solid #e6e6e6;
  z-index: 100;
}

.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  font-size: 12px;
  color: #909399;
  cursor: pointer;
  padding: 4px 12px;
  transition: color 0.3s;
}

.tab-item .el-icon {
  font-size: 22px;
  margin-bottom: 2px;
}

.tab-item.active {
  color: #1a8a7a;
}

.tab-item span {
  font-size: 10px;
}
</style>