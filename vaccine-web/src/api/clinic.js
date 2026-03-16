import request from '@/utils/request'

/**
 * 分页查询门诊列表
 */
export function getClinicPage(params) {
  return request({
    url: '/api/clinic/page',
    method: 'get',
    params
  })
}

/**
 * 获取所有启用的门诊列表
 */
export function getEnabledClinics() {
  return request({
    url: '/api/clinic/enabled',
    method: 'get'
  })
}

/**
 * 根据区域查询门诊
 */
export function getClinicsByArea(params) {
  return request({
    url: '/api/clinic/area',
    method: 'get',
    params
  })
}

/**
 * 获取门诊详情
 */
export function getClinicDetail(id) {
  return request({
    url: `/api/clinic/${id}`,
    method: 'get'
  })
}

/**
 * 新增门诊
 */
export function addClinic(data) {
  return request({
    url: '/api/clinic',
    method: 'post',
    data
  })
}

/**
 * 修改门诊
 */
export function updateClinic(data) {
  return request({
    url: '/api/clinic',
    method: 'put',
    data
  })
}

/**
 * 删除门诊
 */
export function deleteClinic(id) {
  return request({
    url: `/api/clinic/${id}`,
    method: 'delete'
  })
}

/**
 * 修改门诊状态
 */
export function updateClinicStatus(id, status) {
  return request({
    url: `/api/clinic/${id}/status`,
    method: 'put',
    params: { status }
  })
}