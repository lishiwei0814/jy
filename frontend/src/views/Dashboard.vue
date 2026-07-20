<template>
  <div class="dashboard">
    <el-row :gutter="16">
      <el-col v-for="item in metrics" :key="item.label" :span="6">
        <el-card shadow="never">
          <el-statistic :title="item.label" :value="item.value" :precision="item.precision || 0">
            <template #suffix>{{ item.unit }}</template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt-16">
      <el-col :span="16">
        <el-card shadow="never">
          <template #header>
            <span>塘口水质概览</span>
          </template>
          <el-table :data="dashboardData" border>
            <el-table-column label="塘口" min-width="120">
              <template #default="{ row }">{{ row.pond?.name || '-' }}</template>
            </el-table-column>
            <el-table-column label="溶解氧" min-width="100">
              <template #default="{ row }">{{ row.waterQuality?.dissolvedOxygen ?? '-' }} mg/L</template>
            </el-table-column>
            <el-table-column label="pH" min-width="80">
              <template #default="{ row }">{{ row.waterQuality?.ph ?? '-' }}</template>
            </el-table-column>
            <el-table-column label="水温" min-width="100">
              <template #default="{ row }">{{ row.waterQuality?.temperature ?? '-' }} °C</template>
            </el-table-column>
            <el-table-column label="氨氮" min-width="100">
              <template #default="{ row }">{{ row.waterQuality?.ammoniaNitrogen ?? '-' }} mg/L</template>
            </el-table-column>
            <el-table-column label="状态" min-width="100">
              <template #default="{ row }">
                <el-tag v-if="row.waterQuality" :type="getStatusType(row.waterQuality.status)">
                  {{ getStatusText(row.waterQuality.status) }}
                </el-tag>
                <el-tag v-else type="info">暂无数据</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span>最新预警</span>
          </template>
          <el-table :data="recentAlerts" border size="small">
            <el-table-column prop="indicator" label="指标" width="80" />
            <el-table-column label="级别" width="80">
              <template #default="{ row }">
                <el-tag size="small" :type="getLevelTag(row.level)">{{ getLevelText(row.level) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="message" label="内容" min-width="120" show-overflow-tooltip />
          </el-table>
          <el-empty v-if="recentAlerts.length === 0" description="暂无预警" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getDashboardData } from '@/api/water'
import { getPendingCount, getAlertRecords } from '@/api/alert'
import { getProductionStatistics } from '@/api/production'
import dayjs from 'dayjs'

const dashboardData = ref([])
const pendingCount = ref(0)
const todayFeed = ref(0)
const recentAlerts = ref([])

const metrics = computed(() => [
  { label: '塘口数量', value: dashboardData.value.length, unit: '个' },
  { label: '在线监测', value: dashboardData.value.filter(item => item.waterQuality).length, unit: '条' },
  { label: '待处理预警', value: pendingCount.value, unit: '条' },
  { label: '今日投喂', value: todayFeed.value, unit: 'kg', precision: 2 }
])

const getStatusType = status => ({ 0: 'success', 1: 'warning', 2: 'danger' }[status] || 'info')
const getStatusText = status => ({ 0: '正常', 1: '预警', 2: '超标' }[status] || '未知')
const getLevelTag = level => ({ 1: 'info', 2: 'warning', 3: 'danger' }[level] || 'info')
const getLevelText = level => ({ 1: '提示', 2: '警告', 3: '严重' }[level] || '未知')

const loadData = async () => {
  const res = await getDashboardData()
  if (res.code === 200) {
    dashboardData.value = res.data || []
  }
}

const loadPendingCount = async () => {
  try {
    const res = await getPendingCount()
    if (res.code === 200) {
      pendingCount.value = res.data || 0
    }
  } catch (e) {
    console.error(e)
  }
}

const loadRecentAlerts = async () => {
  try {
    const res = await getAlertRecords({ status: 'pending' })
    if (res.code === 200) {
      recentAlerts.value = (res.data || []).slice(0, 5)
    }
  } catch (e) {
    console.error(e)
  }
}

const loadTodayFeed = async () => {
  try {
    const today = dayjs().format('YYYY-MM-DD')
    const res = await getProductionStatistics({ startDate: today, endDate: today, recordType: 'feed' })
    if (res.code === 200) {
      todayFeed.value = res.data?.totalFeed || 0
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadData()
  loadPendingCount()
  loadRecentAlerts()
  loadTodayFeed()
})
</script>

<style scoped>
.dashboard {
  min-height: 100%;
}

.mt-16 {
  margin-top: 16px;
}
</style>
