// 预约相关API
const { get, post, put } = require('../utils/request')

// 创建预约 - 后端从token中获取parentId
const createAppointment = (data) => {
  return post('/appointment/create', data)
}

// 取消预约 - 后端从token中获取parentId
const cancelAppointment = (appointmentId, reason) => {
  return put(`/appointment/cancel/${appointmentId}?reason=${encodeURIComponent(reason)}`)
}

// 获取预约详情
const getAppointmentDetail = (appointmentId) => {
  return get(`/appointment/${appointmentId}`)
}

// 查询家长的预约记录
const getParentAppointments = (parentId, status) => {
  const url = status !== null && status !== undefined ? `/appointment/parent/${parentId}?status=${status}` : `/appointment/parent/${parentId}`
  return get(url)
}

module.exports = {
  createAppointment,
  cancelAppointment,
  getAppointmentDetail,
  getParentAppointments
}




