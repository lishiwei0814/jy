<!-- components/DevicePanel.vue -->
<template>
  <el-card class="device-panel">
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center;">
        <span><el-icon><Monitor /></el-icon> 设备控制</span>
        <el-button type="primary" size="small" @click="refreshDevices">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </div>
    </template>

    <!-- 设备网格 -->
    <el-row :gutter="20">
      <el-col :span="6" v-for="device in devices" :key="device.id">
        <el-card shadow="hover" class="device-card" :class="getStatusClass(device.status)">
          <div class="device-header">
            <el-icon :size="32" :color="getStatusColor(device.status)">
              <component :is="getDeviceIcon(device.deviceType)" />
            </el-icon>
            <el-tag :type="getStatusTag(device.status)" size="small">
              {{ getStatusText(device.status) }}
            </el-tag>
          </div>
          <div class="device-name">{{ device.deviceName }}</div>
          <div class="device-type">{{ getDeviceTypeText(device.deviceType) }}</div>
          <div class="device-actions">
            <el-button
                size="small"
                type="success"
                circle
                :loading="controlling"
                @click="controlDevice(device, 'start')"
                :disabled="device.status === 'running' || device.status === 'fault'"
            >
              <el-icon><VideoPlay /></el-icon>
            </el-button>
            <el-button
                size="small"
                type="danger"
                circle
                :loading="controlling"
                @click="controlDevice(device, 'stop')"
                :disabled="device.status !== 'running'"
            >
              <el-icon><VideoPause /></el-icon>
            </el-button>
            <el-button
                size="small"
                type="info"
                circle
                @click="showDeviceLog(device)"
            >
              <el-icon><Document /></el-icon>
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 设备日志对话框 -->
    <el-dialog v-model="logDialogVisible" :title="`${currentDevice?.deviceName} - 操作日志`" width="700px">
      <el-table :data="deviceLogs" border max-height="400">
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column prop="action" label="操作" width="100">
          <template #default="{ row }">
            <el-tag :type="getActionTag(row.action)" size="small">
              {{ getActionText(row.action) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operator" label="操作人" width="120" />
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Monitor, Refresh, VideoPlay, VideoPause, Document,
  WindPower, Bowl, Connection, Operation
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getDeviceList, startDevice, stopDevice, getDeviceLogs } from '@/api/device'

const userStore = useUserStore()

const props = defineProps({
  pondId: {
    type: Number,
    required: true
  }
})

const devices = ref([])
const deviceLogs = ref([])
const currentDevice = ref(null)
const logDialogVisible = ref(false)
const timer = ref(null)
const controlling = ref(false)

const getDeviceIcon = (type) => {
  const map = {
    aerator: WindPower,
    feeder: Bowl,
    pump: Connection,
    valve: Operation
  }
  return map[type] || Monitor
}

const getDeviceTypeText = (type) => {
  const map = {
    aerator: '增氧机',
    feeder: '投饵机',
    pump: '水泵',
    valve: '阀门'
  }
  return map[type] || type
}

const getStatusClass = (status) => {
  return status === 'running' ? 'status-running' :
      status === 'fault' ? 'status-fault' :
          status === 'online' ? 'status-online' : 'status-offline'
}

const getStatusColor = (status) => {
  const map = {
    running: '#67C23A',
    online: '#409EFF',
    stopped: '#909399',
    fault: '#F56C6C',
    offline: '#909399'
  }
  return map[status] || '#909399'
}

const getStatusTag = (status) => {
  const map = {
    running: 'success',
    online: 'primary',
    stopped: 'info',
    fault: 'danger',
    offline: 'info'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    running: '运行中',
    online: '在线',
    stopped: '已停止',
    fault: '故障',
    offline: '离线'
  }
  return map[status] || status
}

const getActionTag = (action) => {
  const map = { start: 'success', stop: 'danger', restart: 'warning', adjust: 'info' }
  return map[action] || 'info'
}

const getActionText = (action) => {
  const map = { start: '启动', stop: '停止', restart: '重启', adjust: '调节' }
  return map[action] || action
}

const loadDevices = async () => {
  const res = await getDeviceList({ pondId: props.pondId })
  if (res.code === 200) {
    devices.value = res.data || []
  }
}

const refreshDevices = async () => {
  try {
    await loadDevices()
    ElMessage.success('刷新成功')
  } catch (e) {
    ElMessage.error('刷新失败')
  }
}

const controlDevice = async (device, action) => {
  if (controlling.value) return
  controlling.value = true
  const actionText = action === 'start' ? '启动' : '停止'
  const api = action === 'start' ? startDevice : stopDevice

  try {
    const res = await api(device.id, { operator: userStore.user?.realName || userStore.user?.username || '' })
    if (res.code === 200) {
      ElMessage.success(`${device.deviceName} ${actionText}成功`)
      loadDevices()
    } else {
      ElMessage.error(res.message || `${actionText}失败`)
    }
  } catch (error) {
    ElMessage.error(`${actionText}失败: ${error.message}`)
  } finally {
    controlling.value = false
  }
}

const showDeviceLog = async (device) => {
  currentDevice.value = device
  const res = await getDeviceLogs({ deviceId: device.id, limit: 50 })
  if (res.code === 200) {
    deviceLogs.value = res.data || []
  }
  logDialogVisible.value = true
}

onMounted(() => {
  loadDevices()
  // 每30秒刷新一次设备状态
  timer.value = setInterval(loadDevices, 30000)
})

onUnmounted(() => {
  if (timer.value) {
    clearInterval(timer.value)
  }
})
</script>

<style scoped>
.device-panel {
  margin-top: 20px;
}
.device-card {
  margin-bottom: 20px;
  transition: all 0.3s;
}
.device-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}
.device-card.status-running {
  border-left: 4px solid #67C23A;
}
.device-card.status-fault {
  border-left: 4px solid #F56C6C;
}
.device-card.status-online {
  border-left: 4px solid #409EFF;
}
.device-card.status-offline {
  border-left: 4px solid #909399;
  opacity: 0.6;
}
.device-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.device-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 4px;
}
.device-type {
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;
}
.device-actions {
  display: flex;
  gap: 8px;
  justify-content: center;
}
</style>