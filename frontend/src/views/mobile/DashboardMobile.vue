<!-- views/mobile/DashboardMobile.vue -->
<template>
  <div class="mobile-dashboard">
    <!-- 天气与问候 -->
    <div class="greeting-card">
      <div class="greeting-text">
        <div class="time">{{ currentTime }}</div>
        <div class="date">{{ currentDate }}</div>
        <div class="weather">🌤️ 25°C 晴</div>
      </div>
      <div class="greeting-avatar">
        <el-avatar :size="50" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="12" class="stats-row">
      <el-col :span="12" v-for="item in stats" :key="item.label">
        <div class="stat-card" @click="item.action">
          <div class="stat-icon" :style="{ background: item.color }">
            <el-icon><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 塘口状态 -->
    <div class="section-header">
      <span>塘口状态</span>
      <span class="more" @click="$router.push('/mobile/pond')">查看全部 →</span>
    </div>
    <div class="pond-list">
      <div v-for="pond in ponds" :key="pond.id" class="pond-item" @click="$router.push('/mobile/pond')">
        <div class="pond-info">
          <div class="pond-name">{{ pond.name }}</div>
          <div class="pond-species">{{ pond.species }}</div>
        </div>
        <div class="pond-status">
          <el-tag :type="pond.status === 1 ? 'success' : 'info'" size="small">
            {{ pond.status === 1 ? '养殖中' : '空闲' }}
          </el-tag>
          <div class="pond-temp">🌡️ {{ pond.temperature || '--' }}°C</div>
        </div>
      </div>
    </div>

    <!-- 最新预警 -->
    <div class="section-header">
      <span>最新预警</span>
      <span class="more" @click="$router.push('/mobile/alert')">查看全部 →</span>
    </div>
    <div class="alert-list">
      <div v-for="alert in alerts" :key="alert.id" class="alert-item" :class="getAlertLevel(alert.level)">
        <el-icon><Warning /></el-icon>
        <span class="alert-msg">{{ alert.message }}</span>
        <span class="alert-time">{{ alert.time }}</span>
      </div>
      <div v-if="alerts.length === 0" class="empty-tip">暂无预警，一切正常 🎉</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { Odometer, House, Bell, Monitor, Warning } from '@element-plus/icons-vue'

const currentTime = ref('')
const currentDate = ref('')
let timer = null

const stats = ref([
  { label: '养殖塘口', value: '6', icon: House, color: '#409EFF', action: () => {} },
  { label: '运行设备', value: '12', icon: Monitor, color: '#67C23A', action: () => {} },
  { label: '在线设备', value: '10', icon: Odometer, color: '#8B5CF6', action: () => {} },
  { label: '未处理预警', value: '3', icon: Bell, color: '#F56C6C', action: () => {} }
])

const ponds = ref([
  { id: 1, name: '1号塘', species: '南美白对虾', status: 1, temperature: 26.5 },
  { id: 2, name: '2号塘', species: '罗非鱼', status: 1, temperature: 24.8 },
  { id: 3, name: '3号塘', species: '草鱼', status: 0, temperature: '--' },
  { id: 4, name: '4号塘', species: '鲈鱼', status: 1, temperature: 25.2 }
])

const alerts = ref([
  { id: 1, level: 3, message: '1号塘溶解氧偏低(3.8mg/L)', time: '10:32' },
  { id: 2, level: 2, message: '2号塘pH值偏高(8.6)', time: '09:15' }
])

const getAlertLevel = (level) => {
  return level === 3 ? 'danger' : level === 2 ? 'warning' : 'info'
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  currentDate.value = now.toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'short' })
}

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 30000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.mobile-dashboard {
  padding: 0 4px;
}

.greeting-card {
  background: linear-gradient(135deg, #1a8a7a, #0d5e4a);
  border-radius: 16px;
  padding: 20px;
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.greeting-text .time {
  font-size: 24px;
  font-weight: bold;
}

.greeting-text .date {
  font-size: 14px;
  opacity: 0.8;
  margin-top: 4px;
}

.greeting-text .weather {
  font-size: 14px;
  margin-top: 4px;
}

.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 14px;
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  cursor: pointer;
  transition: transform 0.2s;
}

.stat-card:active {
  transform: scale(0.96);
}

.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
  flex-shrink: 0;
}

.stat-info .stat-value {
  font-size: 18px;
  font-weight: bold;
}

.stat-info .stat-label {
  font-size: 12px;
  color: #909399;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0 8px;
  font-size: 15px;
  font-weight: bold;
}

.section-header .more {
  font-size: 12px;
  color: #909399;
  font-weight: normal;
  cursor: pointer;
}

.pond-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.pond-item {
  background: #fff;
  border-radius: 12px;
  padding: 14px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  cursor: pointer;
  transition: transform 0.2s;
}

.pond-item:active {
  transform: scale(0.98);
}

.pond-name {
  font-size: 15px;
  font-weight: 500;
}

.pond-species {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.pond-status {
  text-align: right;
}

.pond-temp {
  font-size: 13px;
  color: #409EFF;
  margin-top: 4px;
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.alert-item {
  background: #fff;
  border-radius: 12px;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  border-left: 4px solid #909399;
}

.alert-item.danger {
  border-left-color: #F56C6C;
}
.alert-item.warning {
  border-left-color: #E6A23C;
}
.alert-item.info {
  border-left-color: #409EFF;
}

.alert-item .el-icon {
  font-size: 18px;
  color: #E6A23C;
}

.alert-item.danger .el-icon {
  color: #F56C6C;
}

.alert-msg {
  flex: 1;
  font-size: 13px;
}

.alert-time {
  font-size: 12px;
  color: #909399;
}

.empty-tip {
  text-align: center;
  padding: 20px;
  color: #909399;
  font-size: 14px;
}
</style>