<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <span>接种记录</span>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="儿童姓名">
          <el-input
            v-model="queryParams.childName"
            placeholder="请输入儿童姓名"
            clearable
          />
        </el-form-item>
        <el-form-item label="疫苗名称">
          <el-select v-model="queryParams.vaccineId" placeholder="请选择疫苗" clearable>
            <el-option
              v-for="vaccine in vaccineList"
              :key="vaccine.id"
              :label="vaccine.vaccineName"
              :value="vaccine.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button type="info" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="childName" label="儿童姓名" width="100" />
        <el-table-column prop="vaccineName" label="疫苗名称" min-width="130" />
        <el-table-column prop="doseNumber" label="剂次" width="70">
          <template #default="{ row }">
            第{{ row.doseNumber }}剂
          </template>
        </el-table-column>
        <el-table-column prop="batchNumber" label="批号" width="120" />
        <el-table-column prop="vaccinationDate" label="接种日期" width="110" />
        <el-table-column prop="clinicName" label="接种门诊" min-width="120" show-overflow-tooltip />
        <el-table-column prop="staffName" label="接种医护" width="90" />
        <el-table-column prop="statusText" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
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

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="接种记录详情"
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentRow">
        <el-descriptions-item label="记录ID">{{ currentRow.id }}</el-descriptions-item>
        <el-descriptions-item label="儿童姓名">{{ currentRow.childName }}</el-descriptions-item>
        <el-descriptions-item label="疫苗名称" :span="2">{{ currentRow.vaccineName }}</el-descriptions-item>
        <el-descriptions-item label="接种剂次">第{{ currentRow.doseNumber }}剂</el-descriptions-item>
        <el-descriptions-item label="疫苗批号">{{ currentRow.batchNumber }}</el-descriptions-item>
        <el-descriptions-item label="接种日期">{{ currentRow.vaccinationDate }}</el-descriptions-item>
        <el-descriptions-item label="接种时间">{{ currentRow.vaccinationTime }}</el-descriptions-item>
        <el-descriptions-item label="接种门诊" :span="2">{{ currentRow.clinicName }}</el-descriptions-item>
        <el-descriptions-item label="接种医护">{{ currentRow.staffName }}</el-descriptions-item>
        <el-descriptions-item label="接种部位">{{ currentRow.injectionSite }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentRow.status)">
            {{ currentRow.statusText }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="不良反应" :span="2">
          {{ currentRow.reaction || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentRow.remark || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ currentRow.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRecordPage, deleteRecord } from '@/api/vaccination'
import { getEnabledVaccines } from '@/api/vaccine'

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  childName: '',
  vaccineId: null,
  dateRange: null
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 疫苗列表
const vaccineList = ref([])

// 详情对话框
const detailVisible = ref(false)
const currentRow = ref(null)

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize,
      childName: queryParams.childName || undefined,
      vaccineId: queryParams.vaccineId || undefined,
      vaccinationDateStart: queryParams.dateRange ? queryParams.dateRange[0] : undefined,
      vaccinationDateEnd: queryParams.dateRange ? queryParams.dateRange[1] : undefined
    }
    const res = await getRecordPage(params)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取接种记录列表失败', error)
  } finally {
    loading.value = false
  }
}

// 加载疫苗列表
const loadVaccines = async () => {
  try {
    const res = await getEnabledVaccines()
    vaccineList.value = res.data
  } catch (error) {
    console.error('加载疫苗列表失败', error)
  }
}

// 查询
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 重置
const handleReset = () => {
  queryParams.childName = ''
  queryParams.vaccineId = null
  queryParams.dateRange = null
  handleQuery()
}

// 查看详情
const handleView = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

// 状态标签类型
const getStatusType = (status) => {
  const map = {
    1: 'success',
    2: 'warning',
    3: 'info'
  }
  return map[status] || ''
}

// 删除接种记录
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该接种记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteRecord(row.id)
    ElMessage.success('删除成功')
    getList()
  })
}

// 初始化
onMounted(() => {
  getList()
  loadVaccines()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>