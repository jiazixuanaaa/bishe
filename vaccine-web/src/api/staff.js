import request from '@/utils/request'

/**
 * 分页查询医护人员列表
 */
export function getStaffPage(params) {
  return request({
    url: '/api/staff/page',
    method: 'get',
    params
  })
}

/**
 * 获取医护人员详情
 */
export function getStaffDetail(id) {
  return request({
    url: `/api/staff/${id}`,
    method: 'get'
  })
}

/**
 * 新增医护人员
 */
export function addStaff(data) {
  return request({
    url: '/api/staff',
    method: 'post',
    data
  })
}

/**
 * 修改医护人员
 */
export function updateStaff(data) {
  return request({
    url: '/api/staff',
    method: 'put',
    data
  })
}

/**
 * 删除医护人员
 */
export function deleteStaff(id) {
  return request({
    url: `/api/staff/${id}`,
    method: 'delete'
  })
}

/**
 * 修改医护人员状态
 */
export function updateStaffStatus(id, status) {
  return request({
    url: `/api/staff/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 重置密码
 */
export function resetPassword(id, newPassword) {
  return request({
    url: `/api/staff/${id}/password`,
    method: 'put',
    params: { newPassword }
  })
}

/**
 * 医护人员自助注册
 */
export function registerStaff(data) {
  return request({
    url: '/api/staff/register',
    method: 'post',
    data
  })
}
