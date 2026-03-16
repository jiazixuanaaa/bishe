<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>接种提醒管理</span>
          <div>
            <el-button type="warning" @click="handleFixData" :loading="fixLoading">
              <el-icon><Tools /></el-icon>
              修复旧数据
            </el-button>
            <el-button type="primary" @click="loadData" :loading="loading">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <div class="stat-card stat-overdue" @click="filterStatus = 'overdue'; loadData()">
            <div class="stat-number">{{ stats.overdue }}</div>
            <div class="stat-label">已逾期</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-today" @click="filterStatus = 'today'; loadData()">
            <div class="stat-number">{{ stats.today }}</div>
            <div class="stat-label">今天到期</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-upcoming" @click="filterStatus = 'upcoming'; loadData()">
            <div class="stat-number">{{ stats.upcoming }}</div>
            <div class="stat-label">7天内到期</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-all" @click="filterStatus = 'all'; loadData()">
            <div class="stat-number">{{ stats.total }}</div>
            <div class="stat-label">全部</div>
          </div>
        </el-col>
      </el-row>

      <!-- 提醒列表 -->
      <el-table :data="reminderList" v-loading="loading" stripe style="width: 100%">
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.reminderType === 'appointment' ? 'danger' : 'warning'" size="small">
              {{ row.reminderTypeText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="130">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" effect="dark">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="childName" label="儿童姓名" width="100" />
        <el-table-column label="性别/月龄" width="100">
          <template #default="{ row }">
            {{ row.genderText }} / {{ row.ageInMonths }}月
          </template>
        </el-table-column>
        <el-table-column prop="vaccineName" label="疫苗名称" width="150" />
        <el-table-column label="剂次" width="100">
          <template #default="{ row }">
            第{{ row.nextDose || 1 }}针 / 共{{ row.totalDose || '?' }}针
          </template>
        </el-table-column>
        <el-table-column label="相关日期" width="120">
          <template #default="{ row }">
            <div v-if="row.reminderType === 'appointment'">
              <div class="date-label">预约日期</div>
              <div class="text-danger">{{ row.appointmentDate }}</div>
            </div>
            <div v-else>
              <div class="date-label">上次接种</div>
              <div>{{ row.lastVaccinationDate || '-' }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="应接种日期" width="120">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.daysUntilNextDose < 0 }">
              {{ row.nextDoseDate }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="parentName" label="家长姓名" width="100" />
        <el-table-column label="联系电话" width="130">
          <template #default="{ row }">
            <div v-if="row.parentPhone" class="phone-cell">
              <div class="phone-number">{{ row.parentPhone }}</div>
              <button class="copy-btn" @click="copyPhone(row.parentPhone)">
                <el-icon size="12"><CopyDocument /></el-icon>
                <span>复制</span>
              </button>
            </div>
            <span v-else class="text-muted">未填写</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleSendReminder(row)">
              去提醒
            </el-button>
            <el-button type="primary" size="small" @click="goToVaccinate(row)">
              去接种
            </el-button>
            <el-button type="danger" size="small" @click="handleDismissReminder(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty v-if="!loading && reminderList.length === 0" description="暂无接种提醒" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, CopyDocument, Tools } from '@element-plus/icons-vue'
import { getNextDoseReminders, fixNextDoseDates, sendReminder, dismissReminder } from '@/api/vaccination'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const fixLoading = ref(false)
const filterStatus = ref('all')
const reminderList = ref([])

// 统计数据
const stats = reactive({
  total: 0,
  overdue: 0,
  today: 0,
  upcoming: 0
})

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const clinicId = userStore.userInfo.clinicId || null
    const res = await getNextDoseReminders({
      clinicId,
      status: filterStatus.value
    })
    reminderList.value = res.data || []

    // 如果是全部状态，计算各状态的数量
    if (filterStatus.value === 'all') {
      stats.total = reminderList.value.length
      stats.overdue = reminderList.value.filter(r => r.status === 'overdue').length
      stats.today = reminderList.value.filter(r => r.status === 'today').length
      stats.upcoming = reminderList.value.filter(r => ['upcoming', 'urgent'].includes(r.status)).length
    }
  } catch (error) {
    console.error('加载提醒列表失败', error)
  } finally {
    loading.value = false
  }
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 'overdue': return 'danger'
    case 'today': return 'warning'
    case 'urgent': return 'warning'
    case 'upcoming': return 'info'
    default: return 'success'
  }
}

// 复制电话
const copyPhone = (phone) => {
  navigator.clipboard.writeText(phone).then(() => {
    ElMessage.success('电话已复制')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

// 跳转到接种登记
const goToVaccinate = (row) => {
  router.push({
    path: '/medical/vaccination',
    query: {
      childId: row.childId,
      childName: row.childName,
      vaccineId: row.vaccineId,
      doseNumber: row.nextDose
    }
  })
}

// 发送提醒
const handleSendReminder = async (row) => {
  const reminderType = row.status === 'overdue' ? 'overdue' : 'timely'
  const reminderTypeText = reminderType === 'overdue' ? '逾期提醒' : '接种提醒'

  try {
    await ElMessageBox.confirm(
      `确定要向家长发送"${reminderTypeText}"吗？\n\n儿童：${row.childName}\n疫苗：${row.vaccineName}\n应接种日期：${row.nextDoseDate}`,
      '发送提醒确认',
      {
        confirmButtonText: '发送',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    await sendReminder({
      parentId: row.parentId,
      childName: row.childName,
      vaccineName: row.vaccineName,
      nextDoseDate: row.nextDoseDate,
      reminderType: reminderType,
      nextDose: row.nextDose || 1,
      totalDose: row.totalDose || 1
    })

    ElMessage.success('提醒已发送')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发送提醒失败', error)
      ElMessage.error('发送失败')
    }
  }
}

// 删除/忽略提醒
const handleDismissReminder = async (row) => {
  const typeText = row.reminderType === 'appointment' ? '预约逾期' : '下一针'

  try {
    await ElMessageBox.confirm(
      `确定要删除此${typeText}提醒吗？\n\n儿童：${row.childName}\n疫苗：${row.vaccineName}\n\n删除后该提醒将不再显示。`,
      '删除提醒确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await dismissReminder({
      reminderType: row.reminderType,
      recordId: row.recordId,
      appointmentId: row.appointmentId
    })

    ElMessage.success('提醒已删除')
    loadData() // 重新加载数据
  } catch (error) {
    console.error('删除出错:', error)
    if (error !== 'cancel') {
      console.error('删除提醒失败', error)
      ElMessage.error('删除失败')
    }
  }
}

// 修复旧数据
const handleFixData = async () => {
  try {
    await ElMessageBox.confirm(
      '此操作将为旧的接种记录自动计算并填充下一针日期，是否继续？',
      '修复数据确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    fixLoading.value = true
    const res = await fixNextDoseDates()
    const count = res.data || 0
    if (count > 0) {
      ElMessage.success(`成功修复 ${count} 条记录`)
      loadData() // 重新加载数据
    } else {
      ElMessage.info('没有需要修复的记录')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('修复数据失败', error)
    }
  } finally {
    fixLoading.value = false
  }
}

onMounted(() => {
  loadData()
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

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-overdue {
  background-color: rgba(245, 108, 108, 0.1);
  border: 1px solid rgba(245, 108, 108, 0.2);
  color: rgba(245, 108, 108, 0.8);
}

.stat-overdue:hover {
  background-color: rgba(245, 108, 108, 0.15);
}

.stat-today {
  background-color: rgba(54, 209, 220, 0.1);
  border: 1px solid rgba(54, 209, 220, 0.2);
  color: rgba(54, 209, 220, 0.85);
}

.stat-today:hover {
  background-color: rgba(54, 209, 220, 0.15);
}

.stat-upcoming {
  background-color: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: rgba(255, 255, 255, 0.7);
}

.stat-upcoming:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.stat-all {
  background-color: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: rgba(255, 255, 255, 0.7);
}

.stat-all:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
}

.stat-label {
  font-size: 14px;
  margin-top: 5px;
}

.filter-row {
  margin-bottom: 20px;
}

.text-danger {
  color: #f56c6c;
  font-weight: bold;
}

.text-muted {
  color: #909399;
}

.date-label {
  font-size: 12px;
  color: #909399;
}

.phone-cell {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
}

.phone-number {
  font-size: 14px;
  color: rgba(255,255,255,0.85);
  font-weight: 500;
  line-height: 1.5;
}

.copy-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 8px;
  font-size: 12px;
  color: rgba(255,255,255,0.55);
  background: transparent;
  border: 1px solid rgba(255,255,255,0.15);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.copy-btn:hover {
  color: #36d1dc;
  border-color: #36d1dc;
  background: rgba(54, 209, 220, 0.08);
}

.copy-btn .el-icon {
  font-size: 12px;
}

.copy-btn span {
  font-size: 12px;
}
</style>
