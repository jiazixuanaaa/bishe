<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约管理</span>
          <el-button type="primary" @click="loadTodayData">
            <el-icon><Refresh /></el-icon>
            刷新当日预约
          </el-button>
        </div>
      </template>

      <!-- Tab切换 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="当日预约" name="today" />
        <el-tab-pane label="全部预约" name="all" />
      </el-tabs>

      <!-- 搜索栏（全部预约时显示） -->
      <el-form v-if="activeTab === 'all'" :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="儿童姓名">
          <el-input
            v-model="queryParams.childName"
            placeholder="请输入儿童姓名"
            clearable
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable>
            <el-option label="待接种" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
            <el-option label="已改期" :value="4" />
            <el-option label="已过期" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="appointmentNo" label="预约单号" width="180" />
        <el-table-column prop="childName" label="儿童姓名" width="100" />
        <el-table-column prop="vaccineName" label="疫苗名称" min-width="150" />
        <el-table-column prop="appointmentDate" label="预约日期" width="120" />
        <el-table-column prop="timeSlot" label="预约时段" width="120" />
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button
              v-if="row.status === 1"
              type="success"
              size="small"
              @click="handleComplete(row)"
            >
              接种登记
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页（全部预约时显示） -->
      <el-pagination
        v-if="activeTab === 'all'"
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
      title="预约详情"
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentRow">
        <el-descriptions-item label="预约单号" :span="2">{{ currentRow.appointmentNo }}</el-descriptions-item>
        <el-descriptions-item label="儿童姓名">{{ currentRow.childName }}</el-descriptions-item>
        <el-descriptions-item label="疫苗名称">{{ currentRow.vaccineName }}</el-descriptions-item>
        <el-descriptions-item label="预约日期">{{ currentRow.appointmentDate }}</el-descriptions-item>
        <el-descriptions-item label="预约时段">{{ currentRow.timeSlot }}</el-descriptions-item>
        <el-descriptions-item label="门诊名称" :span="2">{{ currentRow.clinicName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentRow.status)">
            {{ currentRow.statusText }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预约类型">
          {{ currentRow.appointmentType === 1 ? '在线预约' : '现场预约' }}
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getTodayAppointments, getAppointmentPage, completeAppointment, deleteAppointment } from '@/api/appointment'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

// Tab选项卡
const activeTab = ref('today')

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  childName: '',
  status: null
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 详情对话框
const detailVisible = ref(false)
const currentRow = ref(null)

// 获取当日预约列表（复用分页接口，不限门诊）
const loadTodayData = async () => {
  loading.value = true
  try {
    const today = new Date().toISOString().split('T')[0]
    const res = await getAppointmentPage({
      pageNum: 1,
      pageSize: 100,
      appointmentDateStart: today,
      appointmentDateEnd: today
    })
    tableData.value = res.data.records
  } catch (error) {
    console.error('获取当日预约列表失败', error)
  } finally {
    loading.value = false
  }
}

// 分页查询所有预约
const loadAllData = async () => {
  loading.value = true
  try {
    const res = await getAppointmentPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取预约列表失败', error)
  } finally {
    loading.value = false
  }
}

// Tab切换
const handleTabChange = (tab) => {
  if (tab === 'today') {
    loadTodayData()
  } else {
    loadAllData()
  }
}

// 查询
const handleQuery = () => {
  queryParams.pageNum = 1
  loadAllData()
}

// 重置
const handleReset = () => {
  queryParams.childName = ''
  queryParams.status = null
  handleQuery()
}

// 查看详情
const handleView = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

// 完成接种 - 跳转到接种登记页面
const handleComplete = (row) => {
  router.push({
    path: '/medical/vaccination',
    query: {
      appointmentId: row.id,
      childId: row.childId,
      childName: row.childName,
      vaccineId: row.vaccineId,
      vaccineName: row.vaccineName,
      doseNumber: row.doseNumber,
      clinicId: row.clinicId,
      clinicName: row.clinicName
    }
  })
}

// 状态标签类型
const getStatusType = (status) => {
  const map = {
    1: '',
    2: 'success',
    3: 'info',
    4: 'warning',
    5: 'danger'
  }
  return map[status] || ''
}

// 删除预约
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该预约记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteAppointment(row.id)
    ElMessage.success('删除成功')
    if (activeTab.value === 'today') {
      loadTodayData()
    } else {
      loadAllData()
    }
  })
}

// 初始化
onMounted(() => {
  loadTodayData()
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