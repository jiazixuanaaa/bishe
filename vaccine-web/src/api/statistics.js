import request from '@/utils/request'

export function getAdminStats() {
  return request({ url: '/api/statistics/admin', method: 'get' })
}

export function getMedicalStats() {
  return request({ url: '/api/statistics/medical', method: 'get' })
}

export function getAdminDashboard() {
  return request({ url: '/api/statistics/admin/dashboard', method: 'get' })
}

export function getMedicalDashboard() {
  return request({ url: '/api/statistics/medical/dashboard', method: 'get' })
}

export function getRecentRecords() {
  return request({ url: '/api/statistics/recent-records', method: 'get' })
}

export function getPendingAppointments() {
  return request({ url: '/api/statistics/pending-appointments', method: 'get' })
}

export function getTodayAppointmentsList() {
  return request({ url: '/api/statistics/today-appointments', method: 'get' })
}

export function getChartData() {
  return request({ url: '/api/statistics/chart-data', method: 'get' })
}

export function exportStatistics() {
  return request({ url: '/api/statistics/export', method: 'get', responseType: 'blob' })
}
