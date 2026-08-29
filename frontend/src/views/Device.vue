<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>设备管理</span>
          <el-select v-model="selectedPond" placeholder="选择塘口" style="width:200px;">
            <el-option v-for="item in ponds" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </div>
      </template>
      <DevicePanel v-if="selectedPond" :pond-id="selectedPond" />
      <el-empty v-else description="请选择塘口查看设备" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPondList } from '@/api/pond'
import DevicePanel from '@/components/DevicePanel.vue'

const ponds = ref([])
const selectedPond = ref(null)

const loadPonds = async () => {
  const res = await getPondList()
  if (res.code === 200) {
    ponds.value = res.data || []
    selectedPond.value = ponds.value[0]?.id || null
  }
}

onMounted(loadPonds)
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
