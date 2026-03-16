<template>
  <div class="dashboard-container">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="welcome-text">
        <h2>{{ greetingText }}，{{ staffName }}</h2>
        <p>{{ todayText }} | 今日共 {{ stats.todayAppointments }} 个预约</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToAppointment">
          <div class="stat-content">
            <div class="stat-icon appointment-icon">
              <el-icon :size="32"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayAppointments }}</div>
              <div class="stat-label">今日预约</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToVaccination">
          <div class="stat-content">
            <div class="stat-icon vaccination-icon">
              <el-icon :size="32"><DocumentAdd /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayVaccinations }}</div>
              <div class="stat-label">今日接种</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToAppointment">
          <div class="stat-content">
            <div class="stat-icon pending-icon">
              <el-icon :size="32"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingAppointments }}</div>
              <div class="stat-label">待接种</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToRecord">
          <div class="stat-content">
            <div class="stat-icon completed-icon">
              <el-icon :size="32"><SuccessFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.completedAppointments }}</div>
              <div class="stat-label">已完成</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 今日预约列表 - 独占一行 -->
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>今日预约列表</span>
          <el-button type="primary" size="small" @click="goToAppointment">查看全部</el-button>
        </div>
      </template>
      <el-table :data="appointmentList" stripe style="width: 100%" :max-height="300">
        <el-table-column prop="childName" label="儿童姓名" min-width="100" />
        <el-table-column prop="vaccineName" label="疫苗名称" min-width="140" />
        <el-table-column prop="timeSlot" label="预约时段" min-width="120" />
        <el-table-column label="状态" min-width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" type="primary" size="small" @click="handleVaccination(row)">接种</el-button>
            <el-button type="info" size="small" @click="goToAppointment">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="appointmentList.length === 0" description="今日暂无预约" :image-size="80" />
    </el-card>

    <!-- 图表行：三个图表并排 -->
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header><span>本月接种趋势</span></template>
          <div ref="trendChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header><span>疫苗类型分布</span></template>
          <div ref="pieChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header><span>预约状态分布</span></template>
          <div ref="barChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第三行：完成率 + 时段分布 + 最近接种记录 -->
    <el-row :gutter="20" style="margin-top: 20px;" class="equal-row">
      <el-col :span="8">
        <el-card class="progress-card">
          <template #header><span>今日完成率</span></template>
          <div class="progress-center">
            <el-progress type="dashboard" :percentage="completionRate" :width="140" :stroke-width="12"
              :color="completionRate >= 80 ? '#67c23a' : completionRate >= 50 ? '#e6a23c' : '#f56c6c'">
              <template #default>
                <div class="progress-inner">
                  <span class="progress-value">{{ completionRate }}%</span>
                  <span class="progress-label">完成率</span>
                </div>
              </template>
            </el-progress>
            <div class="progress-detail">
              <div class="detail-item">
                <span class="detail-num success-text">{{ stats.completedAppointments }}</span>
                <span class="detail-label">已完成</span>
              </div>
              <div class="detail-divider"></div>
              <div class="detail-item">
                <span class="detail-num warning-text">{{ stats.pendingAppointments }}</span>
                <span class="detail-label">待接种</span>
              </div>
              <div class="detail-divider"></div>
              <div class="detail-item">
                <span class="detail-num primary-text">{{ stats.todayAppointments }}</span>
                <span class="detail-label">总预约</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header><span>各时段预约分布</span></template>
          <div class="time-slots">
            <div class="slot-item" v-for="slot in timeSlotStats" :key="slot.label">
              <span class="slot-label">{{ slot.label }}</span>
              <el-progress :percentage="slot.percent" :stroke-width="16" :show-text="false"
                :color="slot.percent > 70 ? '#f56c6c' : slot.percent > 40 ? '#e6a23c' : '#67c23a'" />
              <span class="slot-count">{{ slot.count }}人</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近接种记录</span>
              <el-button type="primary" size="small" @click="goToRecord">查看全部</el-button>
            </div>
          </template>
          <div class="record-timeline" v-if="pagedRecords.length > 0">
            <div class="record-item" v-for="(item, index) in pagedRecords" :key="index">
              <div class="record-dot" :class="item.status === 1 ? 'dot-success' : 'dot-warning'"></div>
              <div class="record-info">
                <div class="record-main">
                  <span class="record-child">{{ item.childName }}</span>
                  <el-tag :type="item.status === 1 ? 'success' : 'warning'" size="small">{{ item.statusText }}</el-tag>
                </div>
                <div class="record-vaccine">{{ item.vaccineName }}</div>
                <div class="record-date">{{ item.vaccinationDate }}</div>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无接种记录" :image-size="80" />
          <div class="record-pagination" v-if="recentRecords.length > recordPageSize">
            <el-pagination small layout="prev, pager, next" :total="recentRecords.length"
              :page-size="recordPageSize" v-model:current-page="recordCurrentPage" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { Calendar, DocumentAdd, Clock, SuccessFilled } from '@element-plus/icons-vue'
import { getMedicalDashboard, getChartData, getRecentRecords } from '@/api/statistics'
import * as echarts from 'echarts'

const router = useRouter()

const stats = ref({ todayAppointments: 0, todayVaccinations: 0, pendingAppointments: 0, completedAppointments: 0 })
const appointmentList = ref([])
const staffName = ref('')
const todayText = ref('')
const greetingText = ref('')

const trendChartRef = ref(null)
const pieChartRef = ref(null)
const barChartRef = ref(null)
let trendChart = null
let pieChart = null
let barChart = null

const recentRecords = ref([])
const recordCurrentPage = ref(1)
const recordPageSize = 3
const pagedRecords = computed(() => {
  const start = (recordCurrentPage.value - 1) * recordPageSize
  return recentRecords.value.slice(start, start + recordPageSize)
})
const completionRate = ref(0)
const timeSlotStats = ref([
  { label: '08:00-09:00', count: 0, percent: 0 },
  { label: '09:00-10:00', count: 0, percent: 0 },
  { label: '10:00-11:00', count: 0, percent: 0 },
  { label: '11:00-12:00', count: 0, percent: 0 },
  { label: '14:00-15:00', count: 0, percent: 0 },
  { label: '15:00-16:00', count: 0, percent: 0 },
  { label: '16:00-17:00', count: 0, percent: 0 }
])

// 初始化日期和问候语
const initGreeting = () => {
  const now = new Date()
  const hour = now.getHours()
  greetingText.value = hour < 12 ? '上午好' : hour < 18 ? '下午好' : '晚上好'
  const weekDays = ['日', '一', '二', '三', '四', '五', '六']
  todayText.value = `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 星期${weekDays[now.getDay()]}`

  try {
    const userStr = localStorage.getItem('userInfo') || sessionStorage.getItem('userInfo')
    if (userStr) {
      const user = JSON.parse(userStr)
      staffName.value = user.staffName || user.username || '医护人员'
    } else {
      staffName.value = '医护人员'
    }
  } catch { staffName.value = '医护人员' }
}

const getStatusType = (status) => ({ 1: '', 2: 'success', 3: 'info', 4: 'warning', 5: 'danger' }[status] || '')
const getStatusText = (status) => ({ 1: '待接种', 2: '已完成', 3: '已取消', 4: '已改期', 5: '已过期' }[status] || '')

const loadDashboardData = async () => {
  try {
    const res = await getMedicalDashboard()
    stats.value = res.data.stats
    appointmentList.value = res.data.appointmentList || []
    // 计算完成率
    const total = Number(stats.value.todayAppointments) || 0
    const completed = Number(stats.value.completedAppointments) || 0
    completionRate.value = total > 0 ? Math.round((completed / total) * 100) : 0
    // 统计各时段预约
    calcTimeSlotStats(appointmentList.value)
  } catch (error) {
    console.error('加载仪表板数据失败', error)
  }
}

const loadChartData = async () => {
  try {
    const res = await getChartData()
    const chartData = res.data
    await nextTick()
    initTrendChart(chartData.monthlyTrend)
    initPieChart(chartData.vaccineTypeDist)
    initBarChart(chartData.appointmentStatusDist)
  } catch (error) {
    console.error('加载图表数据失败', error)
    await nextTick()
    initTrendChart(null)
    initPieChart(null)
    initBarChart(null)
  }
}

const loadRecentRecords = async () => {
  try {
    const res = await getRecentRecords()
    recentRecords.value = (res.data || []).map(item => ({
      ...item,
      statusText: toChineseStatus(item.statusText)
    }))
  } catch (error) {
    console.error('加载最近记录失败', error)
  }
}

const calcTimeSlotStats = (list) => {
  const slotMap = {}
  timeSlotStats.value.forEach(s => { slotMap[s.label] = 0 })
  list.forEach(item => {
    if (item.timeSlot && slotMap[item.timeSlot] !== undefined) {
      slotMap[item.timeSlot]++
    }
  })
  const max = Math.max(...Object.values(slotMap), 1)
  timeSlotStats.value = timeSlotStats.value.map(s => ({
    ...s,
    count: slotMap[s.label] || 0,
    percent: Math.round(((slotMap[s.label] || 0) / max) * 100)
  }))
}

const initTrendChart = (data) => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  const labels = data?.labels || ['暂无数据']
  const values = data?.values || [0]
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '10%', right: '5%', top: '10%', bottom: '15%' },
    xAxis: { type: 'category', data: labels, axisLabel: { fontSize: 11, color: 'rgba(255,255,255,0.5)' }, axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } } },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { color: 'rgba(255,255,255,0.5)' }, splitLine: { lineStyle: { color: 'rgba(255,255,255,0.06)' } } },
    series: [{ data: values, type: 'line', smooth: true, areaStyle: { color: 'rgba(64,158,255,0.15)' }, lineStyle: { color: '#409eff', width: 2 }, itemStyle: { color: '#409eff' } }]
  })
}

const initPieChart = (data) => {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)
  let pieData = []
  if (data?.labels && data?.values) {
    pieData = data.labels.map((label, i) => ({ name: label, value: data.values[i] }))
  }
  if (pieData.length === 0) pieData = [{ name: '暂无数据', value: 0 }]
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12, color: 'rgba(255,255,255,0.6)' } },
    color: ['#67c23a', '#e6a23c', '#409eff', '#f56c6c', '#909399'],
    series: [{ type: 'pie', radius: ['40%', '65%'], center: ['50%', '45%'], label: { show: false }, emphasis: { label: { show: true, fontWeight: 'bold' } }, data: pieData }]
  })
}

const statusLabelMap = {
  'pending': '待接种', 'completed': '已完成', 'cancelled': '已取消', 'expired': '已过期',
  'rescheduled': '已改期', 'Pending': '待接种', 'Completed': '已完成', 'Cancelled': '已取消',
  'Expired': '已过期', 'Rescheduled': '已改期'
}
const toChineseLabel = (label) => statusLabelMap[label] || label

const recordStatusMap = {
  'completed': '已完成', 'Completed': '已完成', 'pending': '待接种', 'Pending': '待接种',
  'abnormal': '异常', 'Abnormal': '异常', 'normal': '正常', 'Normal': '正常'
}
const toChineseStatus = (text) => recordStatusMap[text] || text

const initBarChart = (data) => {
  if (!barChartRef.value) return
  barChart = echarts.init(barChartRef.value)
  const rawLabels = data?.labels || ['待接种', '已完成', '已取消', '已过期']
  const labels = rawLabels.map(toChineseLabel)
  const values = data?.values || [0, 0, 0, 0]
  barChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '8%', right: '5%', top: '10%', bottom: '12%' },
    xAxis: { type: 'category', data: labels, axisLabel: { color: 'rgba(255,255,255,0.5)' }, axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } } },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { color: 'rgba(255,255,255,0.5)' }, splitLine: { lineStyle: { color: 'rgba(255,255,255,0.06)' } } },
    series: [{
      type: 'bar', data: values, barWidth: '40%',
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: (params) => ['#409eff', '#67c23a', '#909399', '#f56c6c', '#e6a23c'][params.dataIndex % 5]
      }
    }]
  })
}

const handleResize = () => { trendChart?.resize(); pieChart?.resize(); barChart?.resize() }

const goToAppointment = () => router.push('/medical/appointment')
const goToVaccination = () => router.push('/medical/vaccination')
const goToRecord = () => router.push('/medical/record')

const handleVaccination = (row) => {
  router.push({
    path: '/medical/vaccination',
    query: {
      appointmentId: row.id, childId: row.childId, childName: row.childName,
      vaccineId: row.vaccineId, vaccineName: row.vaccineName, doseNumber: row.doseNumber,
      clinicId: row.clinicId, clinicName: row.clinicName, batchNumber: row.batchNumber || ''
    }
  })
}

onMounted(() => {
  initGreeting()
  loadDashboardData()
  loadChartData()
  loadRecentRecords()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  pieChart?.dispose()
  barChart?.dispose()
})
</script>

<style scoped>
.dashboard-container { padding: 20px; }

.welcome-banner {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  border-radius: 8px;
  padding: 24px 30px;
  margin-bottom: 20px;
  color: #fff;
}
.welcome-banner h2 { font-size: 22px; margin-bottom: 6px; }
.welcome-banner p { font-size: 14px; opacity: 0.85; }

.stats-row { margin-bottom: 20px; }
.stat-card { cursor: pointer; transition: all 0.3s; }
.stat-card:hover { transform: translateY(-4px); }
.stat-content { display: flex; align-items: center; padding: 8px 0; }
.stat-icon { width: 64px; height: 64px; border-radius: 12px; display: flex; align-items: center; justify-content: center; margin-right: 16px; }
.appointment-icon { background-color: rgba(64,158,255,0.1); color: #409eff; }
.vaccination-icon { background-color: rgba(103,194,58,0.1); color: #67c23a; }
.pending-icon { background-color: rgba(230,162,60,0.1); color: #e6a23c; }
.completed-icon { background-color: rgba(144,147,153,0.1); color: #909399; }
.stat-info { flex: 1; }
.stat-value { font-size: 28px; font-weight: bold; color: rgba(255,255,255,0.9); line-height: 1; margin-bottom: 6px; }
.stat-label { font-size: 13px; color: rgba(255,255,255,0.45); }

.card-header { display: flex; justify-content: space-between; align-items: center; }
.chart-box { height: 220px; }

/* 同行等高 */
.equal-row { display: flex; }
.equal-row > .el-col { display: flex; }
.equal-row > .el-col > .el-card { width: 100%; }

/* 最近接种记录时间线 */
.record-timeline { }
.record-pagination { margin-top: 12px; display: flex; justify-content: center; }
.record-item {
  display: flex;
  align-items: flex-start;
  padding: 6px 0;
  border-bottom: 1px solid rgba(255,255,255,0.06);
  position: relative;
  padding-left: 16px;
}
.record-item:last-child { border-bottom: none; }
.record-dot {
  width: 8px; height: 8px; border-radius: 50%;
  position: absolute; left: 0; top: 10px;
}
.dot-success { background-color: #67c23a; }
.dot-warning { background-color: #e6a23c; }
.record-info { flex: 1; }
.record-main { display: flex; align-items: center; justify-content: space-between; margin-bottom: 2px; }
.record-child { font-size: 13px; font-weight: 500; color: rgba(255,255,255,0.85); }
.record-vaccine { font-size: 12px; color: rgba(255,255,255,0.55); }
.record-date { font-size: 12px; color: rgba(255,255,255,0.35); }

/* 完成率仪表盘 */
.progress-card :deep(.el-card__body) { padding-top: 10px; }
.progress-center { display: flex; flex-direction: column; align-items: center; }
.progress-inner { text-align: center; }
.progress-value { font-size: 28px; font-weight: bold; color: rgba(255,255,255,0.9); display: block; }
.progress-label { font-size: 12px; color: rgba(255,255,255,0.45); }
.progress-detail { display: flex; align-items: center; gap: 20px; margin-top: 20px; }
.detail-item { text-align: center; }
.detail-num { font-size: 22px; font-weight: bold; display: block; }
.detail-label { font-size: 12px; color: rgba(255,255,255,0.45); }
.detail-divider { width: 1px; height: 30px; background-color: rgba(255,255,255,0.1); }
.success-text { color: #67c23a; }
.warning-text { color: #e6a23c; }
.primary-text { color: #409eff; }

/* 时段分布 */
.time-slots { padding: 4px 0; }
.slot-item { display: flex; align-items: center; gap: 10px; margin-bottom: 14px; }
.slot-item:last-child { margin-bottom: 0; }
.slot-label { font-size: 12px; color: rgba(255,255,255,0.55); white-space: nowrap; width: 90px; flex-shrink: 0; }
.slot-item .el-progress { flex: 1; }
.slot-count { font-size: 12px; color: rgba(255,255,255,0.4); white-space: nowrap; width: 36px; text-align: right; flex-shrink: 0; }
</style>
