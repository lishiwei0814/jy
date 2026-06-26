<template>
  <div class="dashboard">
    <el-row :gutter="16">
      <el-col v-for="item in metrics" :key="item.label" :span="6">
        <el-card shadow="never">
          <el-statistic :title="item.label" :value="item.value">
            <template #suffix>{{ item.unit }}</template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="mt-16" shadow="never">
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
        <el-table-column label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.waterQuality ? 'success' : 'info'">
              {{ row.waterQuality ? '有数据' : '暂无数据' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getDashboardData } from '@/api/water'

const dashboardData = ref([])

const metrics = computed(() => [
  { label: '塘口数量', value: dashboardData.value.length, unit: '个' },
  { label: '在线数据', value: dashboardData.value.filter(item => item.waterQuality).length, unit: '条' },
  { label: '异常预警', value: 0, unit: '条' },
  { label: '今日投喂', value: 0, unit: 'kg' }
])

const loadData = async () => {
  const res = await getDashboardData()
  if (res.code === 200) {
    dashboardData.value = res.data || []
  }
}

onMounted(loadData)
</script>

<style scoped>
.dashboard {
  min-height: 100%;
}

.mt-16 {
  margin-top: 16px;
}
</style>
