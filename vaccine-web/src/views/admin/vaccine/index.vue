<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>疫苗管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增疫苗
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="疫苗名称">
          <el-input
            v-model="queryParams.vaccineName"
            placeholder="请输入疫苗名称"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="疫苗类型">
          <el-select v-model="queryParams.vaccineType" placeholder="请选择" clearable>
            <el-option label="一类疫苗（免费）" :value="1" />
            <el-option label="二类疫苗（自费）" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="vaccineCode" label="疫苗编码" width="120" />
        <el-table-column prop="vaccineName" label="疫苗名称" min-width="150" />
        <el-table-column prop="vaccineType" label="疫苗类型" width="130">
          <template #default="{ row }">
            <el-tag :type="row.vaccineType === 1 ? 'success' : 'warning'">
              {{ row.vaccineType === 1 ? '一类疫苗' : '二类疫苗' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="manufacturer" label="生产厂家" min-width="150" />
        <el-table-column prop="doseCount" label="接种剂次" width="100" />
        <el-table-column prop="suitableAgeStart" label="适用月龄" width="120">
          <template #default="{ row }">
            {{ row.suitableAgeStart }}-{{ row.suitableAgeEnd }}月
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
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
        <el-form-item label="疫苗编码" prop="vaccineCode">
          <el-input v-model="formData.vaccineCode" placeholder="请输入疫苗编码" />
        </el-form-item>
        <el-form-item label="疫苗名称" prop="vaccineName">
          <el-input v-model="formData.vaccineName" placeholder="请输入疫苗名称" />
        </el-form-item>
        <el-form-item label="疫苗类型" prop="vaccineType">
          <el-radio-group v-model="formData.vaccineType">
            <el-radio :label="1">一类疫苗（免费）</el-radio>
            <el-radio :label="2">二类疫苗（自费）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="生产厂家" prop="manufacturer">
          <el-input v-model="formData.manufacturer" placeholder="请输入生产厂家" />
        </el-form-item>
        <el-form-item label="规格" prop="specification">
          <el-input v-model="formData.specification" placeholder="请输入规格" />
        </el-form-item>
        <el-form-item label="接种剂次" prop="doseCount">
          <el-input-number v-model="formData.doseCount" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="剂次间隔" prop="intervalDays">
          <el-input-number v-model="formData.intervalDays" :min="0" />
          <span style="margin-left: 8px">天</span>
        </el-form-item>
        <el-form-item label="适用起始月龄" prop="suitableAgeStart">
          <el-input-number v-model="formData.suitableAgeStart" :min="0" />
          <span style="margin-left: 8px">月</span>
        </el-form-item>
        <el-form-item label="适用结束月龄" prop="suitableAgeEnd">
          <el-input-number v-model="formData.suitableAgeEnd" :min="0" />
          <span style="margin-left: 8px">月</span>
        </el-form-item>
        <el-form-item label="疫苗说明" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入疫苗说明"
          />
        </el-form-item>
        <el-form-item label="禁忌症" prop="contraindication">
          <el-input
            v-model="formData.contraindication"
            type="textarea"
            :rows="2"
            placeholder="请输入禁忌症"
          />
        </el-form-item>
        <el-form-item label="注意事项" prop="precautions">
          <el-input
            v-model="formData.precautions"
            type="textarea"
            :rows="2"
            placeholder="请输入注意事项"
          />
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
import { getVaccinePage, addVaccine, updateVaccine, deleteVaccine } from '@/api/vaccine'

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  vaccineName: '',
  vaccineType: null
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增疫苗')
const formRef = ref()
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  vaccineCode: '',
  vaccineName: '',
  vaccineType: 1,
  manufacturer: '',
  specification: '',
  doseCount: 1,
  intervalDays: 0,
  suitableAgeStart: 0,
  suitableAgeEnd: 12,
  description: '',
  contraindication: '',
  precautions: ''
})

// 表单验证规则
const formRules = {
  vaccineCode: [{ required: true, message: '请输入疫苗编码', trigger: 'blur' }],
  vaccineName: [{ required: true, message: '请输入疫苗名称', trigger: 'blur' }],
  vaccineType: [{ required: true, message: '请选择疫苗类型', trigger: 'change' }],
  doseCount: [{ required: true, message: '请输入接种剂次', trigger: 'blur' }]
}

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    const res = await getVaccinePage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取疫苗列表失败', error)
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
  queryParams.vaccineName = ''
  queryParams.vaccineType = null
  handleQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增疫苗'
  Object.assign(formData, {
    id: null,
    vaccineCode: '',
    vaccineName: '',
    vaccineType: 1,
    manufacturer: '',
    specification: '',
    doseCount: 1,
    intervalDays: 0,
    suitableAgeStart: 0,
    suitableAgeEnd: 12,
    description: '',
    contraindication: '',
    precautions: ''
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑疫苗'
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除疫苗"${row.vaccineName}"吗？`, '提示', {
      type: 'warning'
    })
    await deleteVaccine(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error)
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true

    if (formData.id) {
      await updateVaccine(formData.id, formData)
      ElMessage.success('修改成功')
    } else {
      await addVaccine(formData)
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
onMounted(() => {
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