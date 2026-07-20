<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>塘口列表</span>
          <el-button type="primary" @click="openCreate">
            <el-icon><Plus /></el-icon>
            新增塘口
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" border>
        <el-table-column prop="name" label="塘口名称" min-width="120" />
        <el-table-column prop="location" label="位置" min-width="140" />
        <el-table-column prop="area" label="面积" min-width="100" />
        <el-table-column prop="species" label="养殖品种" min-width="120" />
        <el-table-column prop="stockQuantity" label="投放数量" min-width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '养殖中' : '空闲' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑塘口' : '新增塘口'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="塘口名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="面积">
          <el-input-number v-model="form.area" :min="0.1" :precision="1" />
        </el-form-item>
        <el-form-item label="养殖品种">
          <el-input v-model="form.species" />
        </el-form-item>
        <el-form-item label="投放数量">
          <el-input-number v-model="form.stockQuantity" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">空闲</el-radio>
            <el-radio :label="1">养殖中</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addPond, deletePond, getPondList, updatePond } from '@/api/pond'

const tableData = ref([])
const dialogVisible = ref(false)
const submitting = ref(false)
const emptyForm = () => ({ id: null, name: '', location: '', area: 0, species: '', stockQuantity: 0, status: 1 })
const form = reactive(emptyForm())

const loadData = async () => {
  const res = await getPondList()
  if (res.code === 200) {
    tableData.value = res.data || []
  }
}

const openCreate = () => {
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

const handleEdit = row => {
  Object.assign(form, JSON.parse(JSON.stringify(row)))
  dialogVisible.value = true
}

const handleDelete = async id => {
  try {
    await ElMessageBox.confirm('确认删除该塘口吗？', '提示', { type: 'warning' })
  } catch {
    return
  }
  const res = await deletePond(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  }
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    const api = form.id ? updatePond : addPond
    const res = await api(form)
    if (res.code === 200) {
      ElMessage.success(form.id ? '更新成功' : '添加成功')
      dialogVisible.value = false
      loadData()
    }
  } finally {
    submitting.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
