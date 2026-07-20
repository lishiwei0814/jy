<template>
  <div>
    <el-row :gutter="20" class="mb-20">
      <el-col v-for="item in stats" :key="item.label" :span="6">
        <el-card shadow="never">
          <div class="stat-item">
            <div class="stat-value" :style="{ color: item.color }">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="mb-20" shadow="never">
      <el-form inline>
        <el-form-item label="状态">
          <el-select v-model="filters.status" placeholder="全部" clearable @change="loadData">
            <el-option label="待处理" value="pending" />
            <el-option label="已确认" value="confirmed" />
            <el-option label="已解决" value="resolved" />
          </el-select>
        </el-form-item>
        <el-form-item label="塘口">
          <el-select v-model="filters.pondId" placeholder="全部" clearable @change="loadData">
            <el-option v-for="item in ponds" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table :data="tableData" border>
        <el-table-column prop="createTime" label="时间" width="180" />
        <el-table-column prop="pondName" label="塘口" width="120" />
        <el-table-column prop="indicator" label="指标" width="120" />
        <el-table-column prop="actualValue" label="实际值" width="100" />
        <el-table-column prop="threshold" label="阈值" width="100" />
        <el-table-column label="级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelTag(row.level)">{{ getLevelText(row.level) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="预警信息" min-width="220" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'pending'" type="primary" size="small" @click="openHandleDialog(row)">
              处理
            </el-button>
            <el-button v-if="row.status === 'confirmed'" type="success" size="small" @click="submitResolve(row)">
              解决
            </el-button>
            <el-button type="info" size="small" @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="处理预警" width="500px">
      <el-form :model="handleForm" label-width="100px">
        <el-form-item label="预警信息">
          <div>{{ currentAlert?.message }}</div>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input v-model="handleForm.remark" type="textarea" :rows="3" placeholder="请描述处理措施" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitHandle">确认处理</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="预警详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="塘口">{{ currentAlert?.pondName }}</el-descriptions-item>
        <el-descriptions-item label="指标">{{ currentAlert?.indicator }}</el-descriptions-item>
        <el-descriptions-item label="实际值">{{ currentAlert?.actualValue }}</el-descriptions-item>
        <el-descriptions-item label="阈值">{{ currentAlert?.threshold }}</el-descriptions-item>
        <el-descriptions-item label="级别">
          <el-tag :type="getLevelTag(currentAlert?.level)">{{ getLevelText(currentAlert?.level) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(currentAlert?.status)">{{ getStatusText(currentAlert?.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预警信息" :span="2">{{ currentAlert?.message }}</el-descriptions-item>
        <el-descriptions-item v-if="currentAlert?.handlerName" label="处理人">{{ currentAlert?.handlerName }}</el-descriptions-item>
        <el-descriptions-item v-if="currentAlert?.remark" label="处理备注" :span="2">{{ currentAlert?.remark }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPondList } from '@/api/pond'
import { useUserStore } from '@/store/user'
import {
  getAlertRecords,
  getPendingCount,
  handleAlert as handleAlertApi,
  resolveAlert as resolveAlertApi
} from '@/api/alert'

const userStore = useUserStore()

const tableData = ref([])
const ponds = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const submitting = ref(false)
const currentAlert = ref(null)
const filters = reactive({ status: '', pondId: null })
const handleForm = reactive({ remark: '' })
const stats = ref([
  { label: '待处理', value: 0, color: '#F56C6C' },
  { label: '已确认', value: 0, color: '#E6A23C' },
  { label: '已解决', value: 0, color: '#67C23A' },
  { label: '总数', value: 0, color: '#409EFF' }
])

const getLevelTag = level => ({ 1: 'info', 2: 'warning', 3: 'danger' }[level] || 'info')
const getLevelText = level => ({ 1: '提示', 2: '警告', 3: '严重' }[level] || '未知')
const getStatusTag = status => ({ pending: 'danger', confirmed: 'warning', resolved: 'success' }[status] || 'info')
const getStatusText = status => ({ pending: '待处理', confirmed: '已确认', resolved: '已解决' }[status] || status)

const loadPonds = async () => {
  const res = await getPondList()
  if (res.code === 200) {
    ponds.value = res.data || []
  }
}

const loadData = async () => {
  const res = await getAlertRecords({
    status: filters.status || undefined,
    pondId: filters.pondId || undefined
  })
  if (res.code === 200) {
    tableData.value = res.data || []
    stats.value[1].value = tableData.value.filter(item => item.status === 'confirmed').length
    stats.value[2].value = tableData.value.filter(item => item.status === 'resolved').length
    stats.value[3].value = tableData.value.length
  }
  loadPendingCount()
}

const loadPendingCount = async () => {
  const res = await getPendingCount()
  if (res.code === 200) {
    stats.value[0].value = res.data || 0
  }
}

const resetFilters = () => {
  filters.status = ''
  filters.pondId = null
  loadData()
}

const openHandleDialog = row => {
  currentAlert.value = row
  handleForm.remark = ''
  dialogVisible.value = true
}

const submitHandle = async () => {
  if (!currentAlert.value) return
  submitting.value = true
  try {
    const res = await handleAlertApi(currentAlert.value.id, {
      handlerId: userStore.user?.id || '',
      handlerName: userStore.user?.realName || userStore.user?.username || '',
      remark: handleForm.remark
    })
    if (res.code === 200) {
      ElMessage.success('处理成功')
      dialogVisible.value = false
      loadData()
    }
  } finally {
    submitting.value = false
  }
}

const submitResolve = async row => {
  try {
    await ElMessageBox.confirm('确认该预警已解决？', '提示', { type: 'warning' })
  } catch {
    return
  }
  const res = await resolveAlertApi(row.id)
  if (res.code === 200) {
    ElMessage.success('已解决')
    loadData()
  }
}

const viewDetail = row => {
  currentAlert.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadPonds()
  loadData()
})
</script>

<style scoped>
.mb-20 {
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}
</style>
