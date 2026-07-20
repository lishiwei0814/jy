<!-- views/Trace.vue -->
<template>
  <div>
    <el-tabs v-model="activeTab">
      <!-- 批次管理 -->
      <el-tab-pane label="追溯批次" name="batches">
        <el-card>
          <template #header>
            <div style="display:flex;justify-content:space-between;align-items:center;">
              <span>批次列表</span>
              <el-button type="primary" @click="showCreateBatch = true">
                <el-icon><Plus /></el-icon> 创建批次
              </el-button>
            </div>
          </template>

          <!-- 过滤条件 -->
          <el-form inline>
            <el-form-item label="状态">
              <el-select v-model="batchFilters.status" placeholder="全部" clearable @change="loadBatches">
                <el-option label="养殖中" value="growing" />
                <el-option label="已收获" value="harvested" />
                <el-option label="已销售" value="sold" />
              </el-select>
            </el-form-item>
            <el-form-item label="塘口">
              <el-select v-model="batchFilters.pondId" placeholder="全部" clearable @change="loadBatches">
                <el-option v-for="item in ponds" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-form>

          <el-table :data="batches" border>
            <el-table-column prop="batchCode" label="追溯码" width="180">
              <template #default="{ row }">
                <el-tag type="primary" size="large">{{ row.batchCode }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="species" label="品种" width="100" />
            <el-table-column prop="pondName" label="塘口" width="120" />
            <el-table-column prop="initialQuantity" label="投放数量" width="100" />
            <el-table-column prop="currentQuantity" label="当前数量" width="100" />
            <el-table-column prop="stockDate" label="投放日期" width="120" />
            <el-table-column prop="harvestDate" label="收获日期" width="120" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTag(row.status)">{{ getStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="viewTrace(row.batchCode)">
                  溯源
                </el-button>
                <el-button
                    v-if="row.status === 'growing'"
                    type="success"
                    size="small"
                    @click="showHarvestDialog(row)"
                >
                  收获
                </el-button>
                <el-button size="small" @click="generateQR(row.batchCode)">
                  二维码
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 追溯查询 -->
      <el-tab-pane label="追溯查询" name="search">
        <el-card>
          <div style="text-align:center;padding:40px 0;">
            <h3>输入追溯码查询产品溯源信息</h3>
            <div style="display:flex;justify-content:center;gap:10px;margin-top:20px;">
              <el-input
                  v-model="searchCode"
                  placeholder="请输入追溯码，如：TR20240101A1B2C3D4"
                  style="width:400px;"
                  @keyup.enter="searchTrace"
              />
              <el-button type="primary" @click="searchTrace">
                <el-icon><Search /></el-icon> 查询
              </el-button>
            </div>
          </div>

          <!-- 追溯结果 -->
          <div v-if="traceResult" class="trace-result">
            <!-- 批次基本信息 -->
            <el-descriptions :column="3" border title="产品基本信息">
              <el-descriptions-item label="追溯码">
                <el-tag type="primary" size="large">{{ traceResult.batch?.batchCode }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="品种">{{ traceResult.batch?.species }}</el-descriptions-item>
              <el-descriptions-item label="养殖塘口">{{ traceResult.batch?.pondName }}</el-descriptions-item>
              <el-descriptions-item label="投放日期">{{ traceResult.batch?.stockDate }}</el-descriptions-item>
              <el-descriptions-item label="收获日期">{{ traceResult.batch?.harvestDate || '未收获' }}</el-descriptions-item>
              <el-descriptions-item label="品质等级">
                <el-tag :type="traceResult.batch?.qualityGrade === '优' ? 'success' : 'warning'">
                  {{ traceResult.batch?.qualityGrade || '--' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>

            <!-- 追溯时间线 -->
            <el-timeline style="margin-top:30px;">
              <el-timeline-item
                  v-for="(item, index) in traceResult.timeline"
                  :key="index"
                  :timestamp="item.time"
                  placement="top"
              >
                <el-card>
                  <h4>{{ item.stage }}</h4>
                  <p>{{ item.content }}</p>
                  <span style="color:#909399;font-size:12px;">操作人：{{ item.operator }}</span>
                </el-card>
              </el-timeline-item>
            </el-timeline>

            <!-- 二维码 -->
            <div style="text-align:center;margin-top:30px;">
              <div id="qrcode-container" ref="qrContainer"></div>
              <p style="color:#909399;">扫描二维码查看完整溯源信息</p>
            </div>
          </div>

          <div v-else-if="searched" style="text-align:center;padding:40px 0;">
            <el-empty description="未找到该追溯码，请确认输入是否正确" />
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 创建批次对话框 -->
    <el-dialog v-model="showCreateBatch" title="创建追溯批次" width="600px">
      <el-form :model="batchForm" label-width="100px">
        <el-form-item label="关联塘口">
          <el-select v-model="batchForm.pondId" placeholder="请选择塘口">
            <el-option v-for="item in ponds" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="养殖品种">
          <el-input v-model="batchForm.species" placeholder="如：南美白对虾" />
        </el-form-item>
        <el-form-item label="投放数量">
          <el-input-number v-model="batchForm.initialQuantity" :min="1" />
        </el-form-item>
        <el-form-item label="预计收获日期">
          <el-date-picker v-model="batchForm.harvestDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="认证信息">
          <el-input v-model="batchForm.certificate" placeholder="如：有机认证、绿色食品认证" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateBatch = false">取消</el-button>
        <el-button type="primary" @click="submitBatch" :loading="submitting">确认创建</el-button>
      </template>
    </el-dialog>

    <!-- 收获对话框 -->
    <el-dialog v-model="showHarvest" title="批次收获" width="500px">
      <el-form :model="harvestForm" label-width="120px">
        <el-form-item label="收获数量">
          <el-input-number v-model="harvestForm.quantity" :min="1" :max="currentBatch?.initialQuantity" />
        </el-form-item>
        <el-form-item label="品质等级">
          <el-radio-group v-model="harvestForm.qualityGrade">
            <el-radio label="优">优</el-radio>
            <el-radio label="良">良</el-radio>
            <el-radio label="合格">合格</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="harvestForm.operator" placeholder="操作人姓名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showHarvest = false">取消</el-button>
        <el-button type="success" @click="submitHarvest" :loading="submitting">确认收获</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { getPondList } from '@/api/pond'
import {
  createTraceBatch, getTraceBatches, getTraceInfo,
  addTraceRecord, harvestTraceBatch, updateBatchStatus
} from '@/api/trace'
import QRCode from 'qrcode'

const activeTab = ref('batches')
const ponds = ref([])
const batches = ref([])
const showCreateBatch = ref(false)
const showHarvest = ref(false)
const submitting = ref(false)
const searched = ref(false)
const searchCode = ref('')
const traceResult = ref(null)
const currentBatch = ref(null)
const qrContainer = ref(null)

const batchFilters = reactive({
  status: '',
  pondId: null
})

const batchForm = reactive({
  pondId: null,
  species: '',
  initialQuantity: 0,
  harvestDate: '',
  certificate: ''
})

const harvestForm = reactive({
  quantity: 0,
  qualityGrade: '良',
  operator: ''
})

const getStatusTag = (status) => {
  const map = { growing: 'primary', harvested: 'success', sold: 'info' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { growing: '养殖中', harvested: '已收获', sold: '已销售' }
  return map[status] || status
}

const loadPonds = async () => {
  const res = await getPondList()
  if (res.code === 200) {
    ponds.value = res.data || []
  }
}

const loadBatches = async () => {
  const res = await getTraceBatches({
    status: batchFilters.status || undefined,
    pondId: batchFilters.pondId || undefined
  })
  if (res.code === 200) {
    batches.value = res.data || []
  }
}

const submitBatch = async () => {
  if (!batchForm.pondId || !batchForm.species || !batchForm.initialQuantity) {
    ElMessage.warning('请完善批次信息')
    return
  }
  submitting.value = true
  const res = await createTraceBatch(batchForm)
  submitting.value = false
  if (res.code === 200) {
    ElMessage.success('批次创建成功，追溯码: ' + res.data?.batchCode)
    showCreateBatch.value = false
    Object.assign(batchForm, { pondId: null, species: '', initialQuantity: 0, harvestDate: '', certificate: '' })
    loadBatches()
  }
}

const viewTrace = (code) => {
  activeTab.value = 'search'
  searchCode.value = code
  searchTrace()
}

const searchTrace = async () => {
  if (!searchCode.value) {
    ElMessage.warning('请输入追溯码')
    return
  }
  searched.value = true
  const res = await getTraceInfo(searchCode.value)
  if (res.code === 200) {
    traceResult.value = res.data
    // 生成二维码
    nextTick(() => {
      if (qrContainer.value) {
        qrContainer.value.innerHTML = ''
        QRCode.toCanvas(qrContainer.value, res.data.qrContent, { width: 150 }, (error) => {
          if (error) console.error(error)
        })
      }
    })
  } else {
    traceResult.value = null
    ElMessage.warning('未找到该追溯码')
  }
}

const showHarvestDialog = (row) => {
  currentBatch.value = row
  harvestForm.quantity = row.currentQuantity || 0
  harvestForm.operator = ''
  showHarvest.value = true
}

const submitHarvest = async () => {
  if (!harvestForm.quantity || !harvestForm.operator) {
    ElMessage.warning('请填写完整信息')
    return
  }
  submitting.value = true
  const res = await harvestTraceBatch(currentBatch.value.batchCode, {
    harvestQuantity: harvestForm.quantity,
    qualityGrade: harvestForm.qualityGrade,
    operator: harvestForm.operator
  })
  submitting.value = false
  if (res.code === 200) {
    ElMessage.success(res.data?.message || '收获成功')
    showHarvest.value = false
    loadBatches()
  }
}

const generateQR = (code) => {
  ElMessage.info('正在生成二维码...')
  // 实际可调用二维码生成API
}

onMounted(() => {
  loadPonds()
  loadBatches()
})
</script>

<style scoped>
.trace-result {
  margin-top: 30px;
}
</style>