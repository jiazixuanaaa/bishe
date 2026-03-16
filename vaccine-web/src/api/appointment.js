import request from '@/utils/request'

/**
 * 创建预约
 */
export function createAppointment(data) {
  return request({
    url: '/api/appointment/create',
    method: 'post',
    data
  })
}

/**
 * 取消预约
 */
export function cancelAppointment(id, reason) {
  return request({
    url: `/api/appointment/cancel/${id}`,
    method: 'put',
    params: { reason }
  })
}

/**
 * 完成接种
 */
export function completeAppointment(id) {
  return request({
    url: `/api/appointment/complete/${id}`,
    method: 'put'
  })
}

/**
 * 获取预约详情
 */
export function getAppointmentDetail(id) {
  return request({
    url: `/api/appointment/${id}`,
    method: 'get'
  })
}

/**
 * 查询家长的预约记录
 */
export function getParentAppointments(parentId, status) {
  return request({
    url: `/api/appointment/parent/${parentId}`,
    method: 'get',
    params: { status }
  })
}

/**
 * 分页查询预约记录
 */
export function getAppointmentPage(data) {
  return request({
    url: '/api/appointment/page',
    method: 'post',
    data
  })
}

/**
 * 医护端查询当日预约列表
 */
export function getTodayAppointments(clinicId) {
  return request({
    url: `/api/appointment/today/${clinicId}`,
    method: 'get'
  })
}

/**
 * 删除预约记录
 */
export function deleteAppointment(id) {
  return request({
    url: `/api/appointment/${id}`,
    method: 'delete'
  })
}

