<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>水质监测</span>
          <div class="filters">
            <el-select v-model="selectedPond" placeholder="选择塘口" @change="loadData">
              <el-option v-for="item in ponds" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
            <el-radio-group v-model="hours" size="small" @change="loadData">
              <el-radio-button :label="12">12h</el-radio-button>
              <el-radio-button :label="24">24h</el-radio-button>
              <el-radio-button :label="72">3d</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>

      <el-row v-if="latestData" :gutter="20" class="mb-20">
        <el-col v-for="item in latestData" :key="item.key" :span="4">
          <el-statistic :title="item.label" :value="item.value" :precision="2">
            <template #suffix>{{ item.unit }}</template>
          </el-statistic>
        </el-col>
      </el-row>
      <el-row v-else :gutter="20" class="mb-20">
        <el-col v-for="item in statSchema" :key="item.key" :span="4">
          <div style="text-align:center;">
            <div style="font-size:28px;font-weight:bold;color:#909399;">--</div>
            <div style="font-size:14px;color:#909399;margin-top:4px;">{{ item.label }}</div>
          </div>
        </el-col>
      </el-row>

      <div ref="chartRef" class="chart"></div>
    </el-card>
  </div>
</template>

<script setup>
import { nextTick, onMounted, onUnmounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getPondList } from '@/api/pond'
import { getWaterHistory } from '@/api/water'

const chartRef = ref(null)
const ponds = ref([])
const selectedPond = ref(null)
const hours = ref(24)
const statSchema = [
  { key: 'dissolvedOxygen', label: '溶解氧', unit: 'mg/L' },
  { key: 'ph', label: 'pH值', unit: '' },
  { key: 'temperature', label: '水温', unit: '°C' },
  { key: 'ammoniaNitrogen', label: '氨氮', unit: 'mg/L' },
  { key: 'nitrite', label: '亚硝酸盐', unit: 'mg/L' }
]
const latestData = ref(statSchema.map(s => ({ ...s, value: 0 })))

let chartInstance = null
let refreshTimer = null

const loadPonds = async () => {
  const res = await getPondList()
  if (res.code === 200) {
    ponds.value = res.data || []
    selectedPond.value = ponds.value[0]?.id || null
    if (selectedPond.value) {
      loadData()
    }
  }
}

const loadData = async () => {
  if (!selectedPond.value) return
  const res = await getWaterHistory(selectedPond.value, hours.value)
  if (res.code === 200) {
    const data = res.data || []
    renderChart(data)
    if (!data || data.length === 0) {
      latestData.value = null
      return
    }
    updateLatest(data[data.length - 1])
  }
}

const updateLatest = data => {
  latestData.value.forEach(item => {
    item.value = Number(data?.[item.key] || 0)
  })
}

const renderChart = async data => {
  await nextTick()
  if (!chartRef.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['溶解氧', '水温', 'pH'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(item => item.createTime?.slice(11, 16) || ''),
      boundaryGap: false
    },
    yAxis: [
      { type: 'value', name: '溶解氧(mg/L)', min: 0 },
      { type: 'value', name: '水温(°C)', min: 0 }
    ],
    series: [
      { name: '溶解氧', type: 'line', data: data.map(item => item.dissolvedOxygen || 0), smooth: true },
      { name: '水温', type: 'line', data: data.map(item => item.temperature || 0), smooth: true, yAxisIndex: 1 },
      { name: 'pH', type: 'line', data: data.map(item => item.ph || 0), smooth: true }
    ]
  })
  chartInstance.resize()
}

const resizeChart = () => {
  chartInstance?.resize()
}

onMounted(() => {
  loadPonds()
  refreshTimer = window.setInterval(loadData, 30000)
  window.addEventListener('resize', resizeChart)
})

onUnmounted(() => {
  window.clearInterval(refreshTimer)
  window.removeEventListener('resize', resizeChart)
  chartInstance?.dispose()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filters {
  display: flex;
  gap: 12px;
  align-items: center;
}

.mb-20 {
  margin-bottom: 20px;
}

.chart {
  height: 400px;
}
</style>
