<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <span>家长用户管理</span>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="手机号">
          <el-input
            v-model="queryParams.phone"
            placeholder="请输入手机号"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input
            v-model="queryParams.realName"
            placeholder="请输入真实姓名"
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
        <el-table-column prop="phone" label="手机号" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="realName" label="真实姓名" min-width="100" />
        <el-table-column prop="idCard" label="身份证号" min-width="180" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            <span v-if="row.gender === 1">男</span>
            <span v-else-if="row.gender === 0">女</span>
            <span v-else>未设置</span>
          </template>
        </el-table-column>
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
        <el-table-column prop="createTime" label="注册时间" min-width="160" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button type="success" size="small" @click="handleViewChildren(row)">查看儿童</el-button>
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

    <!-- 儿童列表对话框 -->
    <el-dialog v-model="childrenVisible" title="名下儿童" width="700px">
      <el-table :data="childrenList" v-loading="childrenLoading" border stripe>
        <el-table-column prop="childName" label="姓名" width="100" />
        <el-table-column prop="genderText" label="性别" width="80" />
        <el-table-column prop="birthDate" label="出生日期" width="120" />
        <el-table-column prop="ageInMonths" label="月龄" width="80">
          <template #default="{ row }">{{ row.ageInMonths }}个月</template>
        </el-table-column>
        <el-table-column prop="allergyHistory" label="过敏史" show-overflow-tooltip />
      </el-table>
      <el-empty v-if="!childrenLoading && childrenList.length === 0" description="暂无儿童信息" />
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="用户详情"
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentRow">
        <el-descriptions-item label="用户ID">{{ currentRow.id }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentRow.phone }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ currentRow.nickname }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ currentRow.realName || '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="身份证号" :span="2">{{ currentRow.idCard || '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="性别">
          <span v-if="currentRow.gender === 1">男</span>
          <span v-else-if="currentRow.gender === 0">女</span>
          <span v-else>未设置</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentRow.status === 1 ? 'success' : 'danger'">
            {{ currentRow.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间" :span="2">{{ currentRow.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间" :span="2">{{ currentRow.updateTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getParentUserPage, updateParentUserStatus } from '@/api/user'
import { getChildrenByParent } from '@/api/child'

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  phone: '',
  realName: ''
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 详情对话框
const detailVisible = ref(false)
const currentRow = ref(null)

// 儿童列表对话框
const childrenVisible = ref(false)
const childrenList = ref([])
const childrenLoading = ref(false)

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    const res = await getParentUserPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取用户列表失败', error)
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
  queryParams.phone = ''
  queryParams.realName = ''
  handleQuery()
}

// 修改状态
const handleStatusChange = async (row) => {
  try {
    await updateParentUserStatus(row.id, row.status)
    ElMessage.success('状态修改成功')
    getList()
  } catch (error) {
    console.error('修改状态失败', error)
    row.status = row.status === 1 ? 0 : 1
  }
}

// 查看详情
const handleView = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

// 查看名下儿童
const handleViewChildren = async (row) => {
  childrenVisible.value = true
  childrenLoading.value = true
  childrenList.value = []
  try {
    const res = await getChildrenByParent(row.id)
    childrenList.value = res.data || res || []
  } catch (error) {
    console.error('获取儿童列表失败', error)
  } finally {
    childrenLoading.value = false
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

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
