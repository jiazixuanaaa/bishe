<template>
  <div class="page-container">
    <!-- 统计数据卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #409eff;">
              <el-icon :size="30"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ summaryData.totalRecords }}</div>
              <div class="stat-label">总接种记录</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #67c23a;">
              <el-icon :size="30"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ summaryData.totalChildren }}</div>
              <div class="stat-label">儿童总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #e6a23c;">
              <el-icon :size="30"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ summaryData.totalAppointments }}</div>
              <div class="stat-label">预约总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon :size="30"><Operation /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ summaryData.totalVaccines }}</div>
              <div class="stat-label">疫苗种类</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card header="月度接种趋势">
          <div ref="monthlyTrendChart" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="疫苗类型分布">
          <div ref="vaccineTypeChart" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card header="预约状态统计">
          <div ref="appointmentStatusChart" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>数据导出</span>
              <el-button type="primary" size="small" :loading="exporting" @click="handleExport">导出Excel</el-button>
            </div>
          </template>
          <div style="color: #909399; font-size: 14px;">
            <p>说明：</p>
            <ul style="padding-left: 20px;">
              <li>点击导出按钮将下载统计数据Excel文件</li>
              <li>包含接种记录、预约记录等汇总数据</li>
            </ul>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, User, Calendar, Operation } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getAdminStats, getChartData, exportStatistics } from '@/api/statistics'

let monthlyChart = null
let vaccineChart = null
let appointmentChart = null

const monthlyTrendChart = ref(null)
const vaccineTypeChart = ref(null)
const appointmentStatusChart = ref(null)
const exporting = ref(false)

const summaryData = reactive({
  totalRecords: 0,
  totalChildren: 0,
  totalAppointments: 0,
  totalVaccines: 0
})

const loadData = async () => {
  try {
    const [statsRes, chartRes] = await Promise.all([getAdminStats(), getChartData()])
    summaryData.totalVaccines = statsRes.data?.vaccineCount || 0
    summaryData.totalChildren = chartRes.data?.totalChildren || statsRes.data?.childCount || 0
    summaryData.totalAppointments = chartRes.data?.totalAppointments || statsRes.data?.appointmentCount || 0
    summaryData.totalRecords = chartRes.data?.totalRecords || 0

    initMonthlyTrendChart(chartRes.data?.monthlyTrend)
    initVaccineTypeChart(chartRes.data?.vaccineTypeDist)
    initAppointmentStatusChart(chartRes.data?.appointmentStatusDist)
  } catch (error) {
    console.error('加载统计数据失败', error)
    initMonthlyTrendChart(null)
    initVaccineTypeChart(null)
    initAppointmentStatusChart(null)
  }
}

const initMonthlyTrendChart = (data) => {
  monthlyChart = echarts.init(monthlyTrendChart.value)
  const labels = data?.labels || ['1月','2月','3月','4月','5月','6月','7月','8月','9月','10月','11月','12月']
  const values = data?.values || []
  monthlyChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: labels, axisLabel: { color: 'rgba(255,255,255,0.5)' }, axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } } },
    yAxis: { type: 'value', axisLabel: { color: 'rgba(255,255,255,0.5)' }, splitLine: { lineStyle: { color: 'rgba(255,255,255,0.06)' } } },
    series: [{
      name: '接种数量', type: 'line', data: values, smooth: true,
      itemStyle: { color: '#409eff' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ])
      }
    }]
  })
}

const initVaccineTypeChart = (data) => {
  vaccineChart = echarts.init(vaccineTypeChart.value)
  const pieData = (data?.labels || []).map((label, i) => ({
    value: (data?.values || [])[i] || 0, name: label
  }))
  vaccineChart.setOption({
    tooltip: { trigger: 'item', formatter: '{a} <br/>{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', right: 10, top: 'center', textStyle: { color: 'rgba(255,255,255,0.6)' } },
    series: [{
      name: '疫苗类型', type: 'pie', radius: ['40%', '70%'],
      itemStyle: { borderRadius: 10, borderColor: 'rgba(0,0,0,0.3)', borderWidth: 2 },
      label: { show: false, position: 'center' },
      emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
      labelLine: { show: false },
      data: pieData.length ? pieData : [{ value: 0, name: '暂无数据' }]
    }]
  })
}

const initAppointmentStatusChart = (data) => {
  appointmentChart = echarts.init(appointmentStatusChart.value)
  const labels = data?.labels || ['待接种', '已完成', '已取消', '已改期', '已过期']
  const values = data?.values || []
  appointmentChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'category', data: labels, axisLabel: { color: 'rgba(255,255,255,0.5)' }, axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } } },
    yAxis: { type: 'value', axisLabel: { color: 'rgba(255,255,255,0.5)' }, splitLine: { lineStyle: { color: 'rgba(255,255,255,0.06)' } } },
    series: [{
      name: '数量', type: 'bar', data: values, barWidth: '50%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409eff' }, { offset: 1, color: '#1890ff' }
        ])
      }
    }]
  })
}

const handleExport = async () => {
  exporting.value = true
  try {
    const res = await exportStatistics()
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `统计数据_${new Date().toISOString().slice(0, 10)}.xlsx`
    a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败')
  } finally {
    exporting.value = false
  }
}

const handleResize = () => {
  monthlyChart?.resize()
  vaccineChart?.resize()
  appointmentChart?.resize()
}

onMounted(async () => {
  await loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  monthlyChart?.dispose()
  vaccineChart?.dispose()
  appointmentChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.page-container { padding: 20px; }
.stats-row { margin-bottom: 20px; }
.stat-item { display: flex; align-items: center; }
.stat-icon { width: 60px; height: 60px; border-radius: 10px; display: flex; align-items: center; justify-content: center; color: white; margin-right: 15px; }
.stat-info { flex: 1; }
.stat-value { font-size: 28px; font-weight: bold; color: rgba(255,255,255,0.9); line-height: 1; margin-bottom: 5px; }
.stat-label { font-size: 14px; color: rgba(255,255,255,0.45); }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
