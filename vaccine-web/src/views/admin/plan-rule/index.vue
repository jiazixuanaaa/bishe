<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>接种计划规则管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增规则
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="疫苗">
          <el-select v-model="queryParams.vaccineId" placeholder="请选择疫苗" clearable filterable>
            <el-option
              v-for="vaccine in vaccineList"
              :key="vaccine.id"
              :label="vaccine.vaccineName"
              :value="vaccine.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="剂次">
          <el-input-number v-model="queryParams.doseNumber" :min="1" :max="10" placeholder="请输入剂次" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="vaccineName" label="疫苗名称" min-width="150" />
        <el-table-column prop="doseNumber" label="剂次" width="80" />
        <el-table-column prop="ageType" label="年龄类型" width="100">
          <template #default="{ row }">
            {{ getAgeTypeText(row.ageType) }}
          </template>
        </el-table-column>
        <el-table-column prop="ageValue" label="年龄值" width="100" />
        <el-table-column prop="description" label="规则说明" min-width="200" show-overflow-tooltip />
        <el-table-column prop="priority" label="优先级" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        class="pagination"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="疫苗" prop="vaccineId">
          <el-select v-model="formData.vaccineId" placeholder="请选择疫苗" filterable>
            <el-option
              v-for="vaccine in vaccineList"
              :key="vaccine.id"
              :label="vaccine.vaccineName"
              :value="vaccine.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="剂次" prop="doseNumber">
          <el-input-number v-model="formData.doseNumber" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="年龄类型" prop="ageType">
          <el-radio-group v-model="formData.ageType">
            <el-radio :label="1">天</el-radio>
            <el-radio :label="2">月</el-radio>
            <el-radio :label="3">年</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年龄值" prop="ageValue">
          <el-input-number v-model="formData.ageValue" :min="0" />
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-input-number v-model="formData.priority" :min="0" />
          <span style="color: #909399; margin-left: 8px;">数字越小优先级越高</span>
        </el-form-item>
        <el-form-item label="规则说明" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入规则说明"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getPlanRulePage, addPlanRule, updatePlanRule, deletePlanRule, updatePlanRuleStatus } from '@/api/plan-rule'
import { getVaccineList } from '@/api/vaccine'

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  vaccineId: null,
  doseNumber: null
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 疫苗列表
const vaccineList = ref([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增规则')
const formRef = ref()
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  vaccineId: null,
  doseNumber: 1,
  ageType: 2,
  ageValue: 0,
  description: '',
  priority: 0,
  status: 1
})

// 表单验证规则
const formRules = {
  vaccineId: [{ required: true, message: '请选择疫苗', trigger: 'change' }],
  doseNumber: [{ required: true, message: '请输入剂次', trigger: 'blur' }],
  ageType: [{ required: true, message: '请选择年龄类型', trigger: 'change' }],
  ageValue: [{ required: true, message: '请输入年龄值', trigger: 'blur' }]
}

// 获取年龄类型文本
const getAgeTypeText = (type) => {
  const map = { 1: '天', 2: '月', 3: '年' }
  return map[type] || ''
}

// 加载疫苗列表
const loadVaccineList = async () => {
  try {
    const res = await getVaccineList()
    vaccineList.value = res.data || []
  } catch (error) {
    console.error('加载疫苗列表失败', error)
  }
}

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    const res = await getPlanRulePage(queryParams)
    const records = res.data.records || []

    // 关联疫苗名称
    tableData.value = records.map(item => {
      const vaccine = vaccineList.value.find(v => v.id === item.vaccineId)
      return {
        ...item,
        vaccineName: vaccine ? vaccine.vaccineName : ''
      }
    })
    total.value = res.data.total
  } catch (error) {
    console.error('获取计划规则列表失败', error)
  } finally {
    loading.value = false
  }
}

// 查询
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 重置
const handleReset = () => {
  queryParams.vaccineId = null
  queryParams.doseNumber = null
  handleQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增规则'
  Object.assign(formData, {
    id: null,
    vaccineId: null,
    doseNumber: 1,
    ageType: 2,
    ageValue: 0,
    description: '',
    priority: 0,
    status: 1
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑规则'
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该计划规则吗？', '提示', {
      type: 'warning'
    })
    await deletePlanRule(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error)
    }
  }
}

// 修改状态
const handleStatusChange = async (row) => {
  try {
    await updatePlanRuleStatus(row.id, row.status)
    ElMessage.success('状态修改成功')
    getList()
  } catch (error) {
    console.error('修改状态失败', error)
    row.status = row.status === 1 ? 0 : 1
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true

    if (formData.id) {
      await updatePlanRule(formData)
      ElMessage.success('修改成功')
    } else {
      await addPlanRule(formData)
      ElMessage.success('新增成功')
    }

    dialogVisible.value = false
    getList()
  } catch (error) {
    if (error !== false) {
      console.error('提交失败', error)
    }
  } finally {
    submitLoading.value = false
  }
}

// 关闭对话框
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

// 初始化
onMounted(async () => {
  await loadVaccineList()
  getList()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
