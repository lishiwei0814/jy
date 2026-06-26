<!-- views/Production.vue -->
<template>
  <div>
    <el-tabs v-model="activeTab">
      <!-- 生产记录 -->
      <el-tab-pane label="生产记录" name="records">
        <el-card>
          <template #header>
            <div style="display:flex;justify-content:space-between;align-items:center;">
              <span>生产记录</span>
              <el-button type="primary" @click="showAddRecord = true">
                <el-icon><Plus /></el-icon> 添加记录
              </el-button>
            </div>
          </template>

          <!-- 过滤条件 -->
          <el-form inline>
            <el-form-item label="塘口">
              <el-select v-model="recordFilters.pondId" placeholder="全部" clearable @change="loadRecords">
                <el-option v-for="item in ponds" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="类型">
              <el-select v-model="recordFilters.recordType" placeholder="全部" clearable @change="loadRecords">
                <el-option label="投喂" value="feed" />
                <el-option label="用药" value="medicine" />
                <el-option label="投放苗种" value="seed" />
                <el-option label="收获" value="harvest" />
                <el-option label="日常" value="daily" />
              </el-select>
            </el-form-item>
            <el-form-item label="日期">
              <el-date-picker v-model="recordFilters.dateRange" type="daterange"
                              range-separator="至" start-placeholder="开始" end-placeholder="结束"
                              @change="loadRecords" />
            </el-form-item>
          </el-form>

          <el-table :data="records" border>
            <el-table-column prop="recordDate" label="日期" width="120" />
            <el-table-column prop="pondName" label="塘口" width="120" />
            <el-table-column prop="recordType" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getRecordTypeTag(row.recordType)">
                  {{ getRecordTypeText(row.recordType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="category" label="品类" width="120" />
            <el-table-column prop="quantity" label="数量" width="120" />
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column prop="cost" label="成本(元)" width="120">
              <template #default="{ row }">
                <span style="color:#F56C6C;">¥{{ row.cost?.toFixed(2) || '0.00' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="operator" label="操作人" width="100" />
            <el-table-column prop="remark" label="备注" min-width="150" />
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 生产统计 -->
      <el-tab-pane label="生产统计" name="stats">
        <el-card>
          <el-row :gutter="20" class="mb-20">
            <el-col :span="6" v-for="item in statsData" :key="item.label">
              <el-statistic :title="item.label" :value="item.value" :precision="2">
                <template #suffix>{{ item.unit }}</template>
              </el-statistic>
            </el-col>
          </el-row>
          <!-- 图表 -->
          <div ref="statsChartRef" style="height:350px;"></div>
        </el-card>
      </el-tab-pane>

      <!-- 每日日志 -->
      <el-tab-pane label="每日日志" name="daily-log">
        <el-card>
          <template #header>
            <div style="display:flex;justify-content:space-between;align-items:center;">
              <span>每日养殖日志</span>
              <el-button type="primary" @click="showAddLog = true">
                <el-icon><EditPen /></el-icon> 填写日志
              </el-button>
            </div>
          </template>
          <el-table :data="dailyLogs" border>
            <el-table-column prop="logDate" label="日期" width="120" />
            <el-table-column prop="weather" label="天气" width="120" />
            <el-table-column prop="temperature" label="气温(℃)" width="100" />
            <el-table-column prop="feedStatus" label="投喂情况" min-width="120" />
            <el-table-column prop="fishStatus" label="鱼群活动" min-width="120" />
            <el-table-column prop="waterColor" label="水色" width="100" />
            <el-table-column prop="operator" label="记录人" width="100" />
            <el-table-column prop="remark" label="备注" min-width="150" />
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddRecord" title="添加生产记录" width="600px">
      <el-form :model="recordForm" label-width="100px">
        <el-form-item label="塘口">
          <el-select v-model="recordForm.pondId" placeholder="请选择塘口">
            <el-option v-for="item in ponds" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="记录类型">
          <el-select v-model="recordForm.recordType" placeholder="请选择类型">
            <el-option label="投喂" value="feed" />
            <el-option label="用药" value="medicine" />
            <el-option label="投放苗种" value="seed" />
            <el-option label="收获" value="harvest" />
            <el-option label="日常" value="daily" />
          </el-select>
        </el-form-item>
        <el-form-item label="品类">
          <el-input v-model="recordForm.category" placeholder="如：通威饲料" />
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="recordForm.quantity" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="recordForm.unit" placeholder="如：kg" style="width:120px;" />
        </el-form-item>
        <el-form-item label="成本(元)">
          <el-input-number v-model="recordForm.cost" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="recordForm.recordDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="recordForm.remark" type="textarea" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddRecord = false">取消</el-button>
        <el-button type="primary" @click="submitRecord" :loading="submitting">确认添加</el-button>
      </template>
    </el-dialog>

    <!-- 填写日志对话框 -->
    <el-dialog v-model="showAddLog" title="填写每日日志" width="600px">
      <el-form :model="logForm" label-width="100px">
        <el-form-item label="塘口">
          <el-select v-model="logForm.pondId" placeholder="请选择塘口">
            <el-option v-for="item in ponds" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="logForm.logDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="天气">
          <el-input v-model="logForm.weather" placeholder="如：晴、多云、小雨" />
        </el-form-item>
        <el-form-item label="气温">
          <el-input-number v-model="logForm.temperature" :min="-30" :max="50" /> ℃
        </el-form-item>
        <el-form-item label="投喂情况">
          <el-input v-model="logForm.feedStatus" placeholder="投喂量、摄食情况" />
        </el-form-item>
        <el-form-item label="鱼群活动">
          <el-input v-model="logForm.fishStatus" placeholder="活动状态、有无异常" />
        </el-form-item>
        <el-form-item label="水色">
          <el-input v-model="logForm.waterColor" placeholder="水色描述" />
        </el-form-item>
        <el-form-item label="设备运行">
          <el-input v-model="logForm.equipmentStatus" placeholder="设备运行情况" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="logForm.remark" type="textarea" rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddLog = false">取消</el-button>
        <el-button type="primary" @click="submitLog" :loading="submitting">确认提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, EditPen } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getPondList } from '@/api/pond'
import {
  getProductionRecords, addProductionRecord,
  getDailyLogs, addDailyLog,
  getProductionStatistics
} from '@/api/production'

const activeTab = ref('records')
const ponds = ref([])
const records = ref([])
const dailyLogs = ref([])
const showAddRecord = ref(false)
const showAddLog = ref(false)
const submitting = ref(false)
const statsChartRef = ref(null)
let statsChart = null

const recordFilters = reactive({
  pondId: null,
  recordType: '',
  dateRange: null
})

const recordForm = reactive({
  pondId: null,
  recordType: '',
  category: '',
  quantity: 0,
  unit: '',
  cost: 0,
  recordDate: '',
  remark: ''
})

const logForm = reactive({
  pondId: null,
  logDate: '',
  weather: '',
  temperature: 0,
  feedStatus: '',
  fishStatus: '',
  waterColor: '',
  equipmentStatus: '',
  remark: ''
})

const statsData = ref([
  { label: '总投喂量', value: 0, unit: 'kg' },
  { label: '总用药量', value: 0, unit: 'kg' },
  { label: '投放苗种', value: 0, unit: '尾' },
  { label: '总投入成本', value: 0, unit: '元' }
])

const getRecordTypeTag = (type) => {
  const map = { feed: 'success', medicine: 'warning', seed: 'primary', harvest: 'danger', daily: 'info' }
  return map[type] || 'info'
}

const getRecordTypeText = (type) => {
  const map = { feed: '投喂', medicine: '用药', seed: '投放苗种', harvest: '收获', daily: '日常' }
  return map[type] || type
}

const loadPonds = async () => {
  const res = await getPondList()
  if (res.code === 200) {
    ponds.value = res.data || []
  }
}

const loadRecords = async () => {
  const params = {
    pondId: recordFilters.pondId || undefined,
    recordType: recordFilters.recordType || undefined
  }
  if (recordFilters.dateRange) {
    params.startDate = recordFilters.dateRange[0]
    params.endDate = recordFilters.dateRange[1]
  }
  const res = await getProductionRecords(params)
  if (res.code === 200) {
    records.value = res.data || []
  }
}

const loadDailyLogs = async () => {
  const res = await getDailyLogs()
  if (res.code === 200) {
    dailyLogs.value = res.data || []
  }
}

const loadStats = async () => {
  const res = await getProductionStatistics()
  if (res.code === 200) {
    const data = res.data || {}
    statsData.value[0].value = data.totalFeed || 0
    statsData.value[1].value = data.totalMedicine || 0
    statsData.value[2].value = data.totalSeed || 0
    statsData.value[3].value = data.totalCost || 0
    renderStatsChart(data)
  }
}

const renderStatsChart = (data) => {
  nextTick(() => {
    if (!statsChartRef.value) return
    if (!statsChart) {
      statsChart = echarts.init(statsChartRef.value)
    }
    statsChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['投喂', '用药', '成本'] },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
      yAxis: { type: 'value' },
      series: [
        { name: '投喂', type: 'bar', data: [120, 150, 180, 200, 170, 140] },
        { name: '用药', type: 'bar', data: [20, 30, 25, 40, 35, 20] },
        { name: '成本', type: 'line', data: [2000, 2500, 2800, 3200, 2800, 2200] }
      ]
    })
    statsChart.resize()
  })
}

const submitRecord = async () => {
  if (!recordForm.pondId || !recordForm.recordType) {
    ElMessage.warning('请选择塘口和记录类型')
    return
  }
  submitting.value = true
  const res = await addProductionRecord(recordForm)
  submitting.value = false
  if (res.code === 200) {
    ElMessage.success('添加成功')
    showAddRecord.value = false
    Object.assign(recordForm, { pondId: null, recordType: '', category: '',
      quantity: 0, unit: '', cost: 0, recordDate: '', remark: '' })
    loadRecords()
    loadStats()
  }
}

const submitLog = async () => {
  if (!logForm.pondId) {
    ElMessage.warning('请选择塘口')
    return
  }
  submitting.value = true
  const res = await addDailyLog(logForm)
  submitting.value = false
  if (res.code === 200) {
    ElMessage.success('提交成功')
    showAddLog.value = false
    Object.assign(logForm, { pondId: null, logDate: '', weather: '',
      temperature: 0, feedStatus: '', fishStatus: '', waterColor: '',
      equipmentStatus: '', remark: '' })
    loadDailyLogs()
  }
}

onMounted(() => {
  loadPonds()
  loadRecords()
  loadDailyLogs()
  loadStats()
})
</script>

<style scoped>
.mb-20 { margin-bottom: 20px; }
</style>