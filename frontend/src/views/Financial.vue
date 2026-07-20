<!-- views/Financial.vue -->
<template>
  <div>
    <!-- 统计概览 -->
    <el-row :gutter="20" class="mb-20">
      <el-col :span="6" v-for="item in overviewStats" :key="item.label">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value" :style="{ color: item.color }">
              {{ item.prefix }}{{ item.value }}{{ item.suffix }}
            </div>
            <div class="stat-label">{{ item.label }}</div>
            <div class="stat-trend" :style="{ color: item.trend > 0 ? '#67C23A' : '#F56C6C' }">
              <el-icon><component :is="item.trend > 0 ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
              {{ Math.abs(item.trend) }}%
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div style="display:flex;justify-content:space-between;align-items:center;">
              <span>月度营收趋势</span>
              <el-select v-model="selectedYear" @change="loadMonthlyData" style="width:120px;">
                <el-option v-for="y in [2024,2025,2026]" :key="y" :label="y" :value="y" />
              </el-select>
            </div>
          </template>
          <div ref="trendChartRef" style="height:350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>成本构成</span>
          </template>
          <div ref="pieChartRef" style="height:350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 塘口对比 -->
    <el-card class="mt-20">
      <template #header>
        <span>塘口收益对比</span>
      </template>
      <el-table :data="pondComparison" border>
        <el-table-column prop="pondName" label="塘口" width="120" />
        <el-table-column prop="totalCost" label="总成本(元)" width="140">
          <template #default="{ row }">
            ¥{{ row.totalCost?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="totalRevenue" label="总收入(元)" width="140">
          <template #default="{ row }">
            ¥{{ row.totalRevenue?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="profit" label="利润(元)" width="140">
          <template #default="{ row }">
            <span :style="{ color: (row.profit || 0) > 0 ? '#67C23A' : '#F56C6C' }">
              ¥{{ row.profit?.toFixed(2) || '0.00' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="profitMargin" label="利润率" width="120">
          <template #default="{ row }">
            <el-progress :percentage="row.profitMargin || 0"
                         :color="(row.profitMargin || 0) > 30 ? '#67C23A' : '#E6A23C'"
                         :stroke-width="12" />
          </template>
        </el-table-column>
        <el-table-column label="ROI" width="120">
          <template #default="{ row }">
            <el-tag :type="(row.roi || 0) > 0 ? 'success' : 'danger'">
              {{ (row.roi || 0).toFixed(1) }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewDetail(row.pondId)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- ROI分析弹窗 -->
    <el-dialog v-model="showDetail" title="塘口收益详情" width="800px">
      <div v-if="detailData">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="塘口">{{ detailData.pondName }}</el-descriptions-item>
          <el-descriptions-item label="总投入">¥{{ detailData.totalCost?.toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="总收入">¥{{ detailData.totalRevenue?.toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="净利润">
            <span :style="{ color: (detailData.profit || 0) > 0 ? '#67C23A' : '#F56C6C' }">
              ¥{{ detailData.profit?.toFixed(2) }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="利润率" :span="2">
            <el-progress :percentage="detailData.profitMargin || 0"
                         :color="(detailData.profitMargin || 0) > 30 ? '#67C23A' : '#E6A23C'" />
          </el-descriptions-item>
        </el-descriptions>

        <h4 style="margin-top:20px;">成本明细</h4>
        <el-table :data="costBreakdownItems" border>
          <el-table-column prop="name" label="成本项目" />
          <el-table-column prop="value" label="金额(元)">
            <template #default="{ row }">
              ¥{{ row.value?.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="percent" label="占比">
            <template #default="{ row }">
              {{ row.percent?.toFixed(1) }}%
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import { ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import { getPondComparison, getMonthlyTrend, getROIAnalysis } from '@/api/financial'

const trendChartRef = ref(null)
const pieChartRef = ref(null)
let trendChart = null
let pieChart = null

const selectedYear = ref(2025)
const showDetail = ref(false)
const detailData = ref(null)

const overviewStats = ref([
  { label: '总营收', value: 0, prefix: '¥', suffix: '', color: '#409EFF', trend: 12.5 },
  { label: '总成本', value: 0, prefix: '¥', suffix: '', color: '#E6A23C', trend: -3.2 },
  { label: '净利润', value: 0, prefix: '¥', suffix: '', color: '#67C23A', trend: 18.7 },
  { label: '平均利润率', value: 0, prefix: '', suffix: '%', color: '#8B5CF6', trend: 5.6 }
])

const pondComparison = ref([])
const monthlyData = ref([])
const costBreakdownItems = ref([])

const loadOverview = async () => {
  // 加载概览数据
  const stats = await getPondComparison()
  if (stats.code === 200) {
    const data = stats.data || []
    let totalRevenue = 0, totalCost = 0, totalProfit = 0
    data.forEach(item => {
      totalRevenue += item.totalRevenue || 0
      totalCost += item.totalCost || 0
      totalProfit += item.profit || 0
    })
    overviewStats.value[0].value = totalRevenue.toFixed(2)
    overviewStats.value[1].value = totalCost.toFixed(2)
    overviewStats.value[2].value = totalProfit.toFixed(2)
    overviewStats.value[3].value = totalRevenue > 0 ? ((totalProfit / totalRevenue) * 100).toFixed(1) : 0
  }
}

const loadPondComparison = async () => {
  const res = await getPondComparison()
  if (res.code === 200) {
    pondComparison.value = res.data || []
  }
}

const loadMonthlyData = async () => {
  const res = await getMonthlyTrend({ year: selectedYear.value })
  if (res.code === 200) {
    monthlyData.value = res.data?.data || []
    renderTrendChart()
  }
}

const renderTrendChart = () => {
  nextTick(() => {
    if (!trendChartRef.value) return
    if (!trendChart) {
      trendChart = echarts.init(trendChartRef.value)
    }
    const months = monthlyData.value.map(d => d.month)
    const revenue = monthlyData.value.map(d => d.revenue || 0)
    const cost = monthlyData.value.map(d => d.cost || 0)

    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['营收', '成本'] },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: months },
      yAxis: { type: 'value', name: '金额(元)' },
      series: [
        { name: '营收', type: 'bar', data: revenue, color: '#409EFF' },
        { name: '成本', type: 'line', data: cost, color: '#E6A23C' }
      ]
    })
    trendChart.resize()
  })
}

const renderPieChart = () => {
  nextTick(() => {
    if (!pieChartRef.value) return
    if (!pieChart) {
      pieChart = echarts.init(pieChartRef.value)
    }
    const data = [
      { name: '饲料成本', value: 65 },
      { name: '药品成本', value: 12 },
      { name: '苗种成本', value: 8 },
      { name: '人工成本', value: 10 },
      { name: '水电成本', value: 5 }
    ]
    pieChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}%' },
      series: {
        type: 'pie',
        radius: ['40%', '70%'],
        label: { formatter: '{b}\n{d}%' },
        data: data.map(d => ({ name: d.name, value: d.value }))
      }
    })
    pieChart.resize()
  })
}

const viewDetail = (pondId) => {
  // 获取详情数据
  const pond = pondComparison.value.find(p => p.pondId === pondId)
  if (pond) {
    detailData.value = pond
    // 构建成本明细
    const breakdown = pond.costBreakdown || {}
    const total = Object.values(breakdown).reduce((sum, v) => sum + (v || 0), 0)
    costBreakdownItems.value = Object.entries(breakdown).map(([name, value]) => ({
      name,
      value: value || 0,
      percent: total > 0 ? ((value || 0) / total * 100) : 0
    }))
    showDetail.value = true
  }
}

// 窗口自适应
const handleResize = () => {
  trendChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
  loadOverview()
  loadPondComparison()
  loadMonthlyData()
  renderPieChart()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.mb-20 { margin-bottom: 20px; }
.mt-20 { margin-top: 20px; }
.stat-item { text-align: center; }
.stat-value { font-size: 28px; font-weight: bold; }
.stat-label { font-size: 14px; color: #909399; margin-top: 4px; }
.stat-trend { font-size: 13px; margin-top: 4px; display: flex; align-items: center; justify-content: center; gap: 4px; }
</style>