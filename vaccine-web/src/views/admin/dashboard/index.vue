<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToPage('/admin/vaccine')">
          <div class="stat-content">
            <div class="stat-icon vaccine-icon">
              <el-icon :size="40"><Memo /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.vaccineCount }}</div>
              <div class="stat-label">疫苗种类</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToPage('/admin/child')">
          <div class="stat-content">
            <div class="stat-icon child-icon">
              <el-icon :size="40"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.childCount }}</div>
              <div class="stat-label">儿童档案</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToPage('/admin/statistics')">
          <div class="stat-content">
            <div class="stat-icon appointment-icon">
              <el-icon :size="40"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.appointmentCount }}</div>
              <div class="stat-label">今日预约</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToPage('/admin/staff')">
          <div class="stat-content">
            <div class="stat-icon staff-icon">
              <el-icon :size="40"><UserFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.staffCount }}</div>
              <div class="stat-label">医护人员</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 运营概览 -->
    <el-card class="todo-section" header="运营概览">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="todo-item" @click="goToPage('/admin/user')">
            <div class="todo-count warning">{{ todoStats.newUsersToday }}</div>
            <div class="todo-label">今日新注册</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="todo-item" @click="goToPage('/admin/community')">
            <div class="todo-count danger">{{ todoStats.newPostsToday }}</div>
            <div class="todo-label">今日新帖</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="todo-item" @click="goToPage('/admin/user')">
            <div class="todo-count primary">{{ todoStats.parentCount }}</div>
            <div class="todo-label">注册家长</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="todo-item" @click="goToPage('/admin/clinic')">
            <div class="todo-count success">{{ todoStats.clinicCount }}</div>
            <div class="todo-label">门诊数量</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 数据概览 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card header="最近接种记录">
          <el-table :data="recentRecords" :show-header="true" style="width: 100%">
            <el-table-column prop="childName" label="儿童姓名" width="100" />
            <el-table-column prop="vaccineName" label="疫苗名称" min-width="120" />
            <el-table-column prop="vaccinationDate" label="接种日期" width="110" />
            <el-table-column prop="statusText" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ row.statusText }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card header="待处理预约">
          <el-table :data="pendingAppointments" :show-header="true" style="width: 100%">
            <el-table-column prop="childName" label="儿童姓名" width="100" />
            <el-table-column prop="vaccineName" label="疫苗名称" min-width="120" />
            <el-table-column prop="appointmentDate" label="预约日期" width="110" />
            <el-table-column prop="timeSlot" label="时段" width="100" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Memo, User, UserFilled, Calendar } from '@element-plus/icons-vue'
import { getAdminDashboard } from '@/api/statistics'

const router = useRouter()

// 统计数据
const stats = ref({
  vaccineCount: 0,
  childCount: 0,
  appointmentCount: 0,
  staffCount: 0
})

// 待办事项统计
const todoStats = ref({
  newUsersToday: 0,
  newPostsToday: 0,
  parentCount: 0,
  clinicCount: 0
})

// 最近接种记录
const recentRecords = ref([])

// 待处理预约
const pendingAppointments = ref([])

// 加载仪表板数据
const loadDashboardData = async () => {
  try {
    const res = await getAdminDashboard()
    stats.value = res.data.stats
    recentRecords.value = res.data.recentRecords || []
    pendingAppointments.value = res.data.pendingAppointments || []
    // 待办事项数据
    if (res.data.todoStats) {
      todoStats.value = res.data.todoStats
    }
  } catch (error) {
    console.error('加载仪表板数据失败', error)
  }
}

// 跳转页面
const goToPage = (path) => {
  router.push(path)
}

// 获取状态标签类型
const getStatusType = (status) => {
  const map = {
    1: 'success',
    2: 'warning',
    3: 'info'
  }
  return map[status] || ''
}

// 初始化
onMounted(() => {
  loadDashboardData()
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stat-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.vaccine-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.child-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.appointment-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.staff-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: rgba(255,255,255,0.9);
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: rgba(255,255,255,0.45);
}

.todo-section {
  margin-bottom: 20px;
}

.todo-item {
  text-align: center;
  padding: 20px 0;
  cursor: pointer;
  border-radius: 8px;
  transition: background-color 0.3s;
}

.todo-item:hover {
  background-color: rgba(255,255,255,0.06);
}

.todo-count {
  font-size: 36px;
  font-weight: bold;
  line-height: 1;
  margin-bottom: 10px;
}

.todo-count.warning {
  color: #e6a23c;
}

.todo-count.danger {
  color: #f56c6c;
}

.todo-count.primary {
  color: #409eff;
}

.todo-count.success {
  color: #67c23a;
}

.todo-label {
  font-size: 14px;
  color: rgba(255,255,255,0.45);
}
</style>

