<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>儿童档案管理</span>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="儿童姓名">
          <el-input
            v-model="queryParams.childName"
            placeholder="请输入儿童姓名"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="queryParams.gender" placeholder="请选择" clearable>
            <el-option label="男" :value="1" />
            <el-option label="女" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="监护人电话">
          <el-input
            v-model="queryParams.guardianPhone"
            placeholder="请输入监护人电话"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="childName" label="姓名" width="100" />
        <el-table-column prop="genderText" label="性别" width="80" />
        <el-table-column prop="birthDate" label="出生日期" width="120" />
        <el-table-column prop="ageInMonths" label="月龄" width="80">
          <template #default="{ row }">
            {{ row.ageInMonths }}月
          </template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" width="180">
          <template #default="{ row }">
            {{ maskIdCard(row.idCard) }}
          </template>
        </el-table-column>
        <el-table-column prop="guardianName" label="监护人" width="100" />
        <el-table-column prop="guardianPhone" label="联系电话" width="120" />
        <el-table-column prop="bloodType" label="血型" width="80" />
        <el-table-column prop="allergyHistory" label="过敏史" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button type="success" size="small" @click="handleViewRecords(row)">接种记录</el-button>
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
      title="儿童档案详情"
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentRow">
        <el-descriptions-item label="儿童姓名">{{ currentRow.childName }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ currentRow.genderText }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ currentRow.birthDate }}</el-descriptions-item>
        <el-descriptions-item label="月龄">{{ currentRow.ageInMonths }}月</el-descriptions-item>
        <el-descriptions-item label="身份证号" :span="2">{{ currentRow.idCard }}</el-descriptions-item>
        <el-descriptions-item label="出生证明号" :span="2">{{ currentRow.birthCertificate }}</el-descriptions-item>
        <el-descriptions-item label="监护人姓名">{{ currentRow.guardianName }}</el-descriptions-item>
        <el-descriptions-item label="监护人关系">{{ currentRow.guardianRelation }}</el-descriptions-item>
        <el-descriptions-item label="监护人电话" :span="2">{{ currentRow.guardianPhone }}</el-descriptions-item>
        <el-descriptions-item label="居住地址" :span="2">{{ currentRow.address }}</el-descriptions-item>
        <el-descriptions-item label="血型">{{ currentRow.bloodType }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentRow.status === 1 ? 'success' : 'danger'">
            {{ currentRow.status === 1 ? '正常' : '停用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="过敏史" :span="2">
          {{ currentRow.allergyHistory || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="既往病史" :span="2">
          {{ currentRow.medicalHistory || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ currentRow.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 接种记录对话框 -->
    <el-dialog
      v-model="recordsVisible"
      title="接种记录"
      width="900px"
    >
      <el-table :data="records" border stripe v-loading="recordsLoading">
        <el-table-column prop="vaccinationDate" label="接种日期" width="120" />
        <el-table-column prop="vaccineName" label="疫苗名称" min-width="150" />
        <el-table-column prop="doseNumber" label="剂次" width="80" />
        <el-table-column prop="batchNumber" label="批号" width="150" />
        <el-table-column prop="clinicName" label="接种门诊" min-width="150" />
        <el-table-column prop="staffName" label="接种医护" width="100" />
        <el-table-column prop="statusText" label="状态" width="100" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getChildPage } from '@/api/child'
import { getChildRecords } from '@/api/vaccination'
import { maskIdCard } from '@/utils/status'

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  childName: '',
  gender: null,
  guardianPhone: ''
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 详情对话框
const detailVisible = ref(false)
const currentRow = ref(null)

// 接种记录对话框
const recordsVisible = ref(false)
const records = ref([])
const recordsLoading = ref(false)

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    const res = await getChildPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取儿童档案列表失败', error)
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
  queryParams.childName = ''
  queryParams.gender = null
  queryParams.guardianPhone = ''
  handleQuery()
}

// 查看详情
const handleView = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

// 查看接种记录
const handleViewRecords = async (row) => {
  recordsVisible.value = true
  recordsLoading.value = true
  try {
    const res = await getChildRecords(row.id)
    records.value = res.data
  } catch (error) {
    console.error('获取接种记录失败', error)
  } finally {
    recordsLoading.value = false
  }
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