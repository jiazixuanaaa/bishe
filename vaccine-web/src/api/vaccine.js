import request from '@/utils/request'

/**
 * 分页查询疫苗
 */
export function getVaccinePage(params) {
  return request({
    url: '/api/vaccine/page',
    method: 'get',
    params
  })
}

/**
 * 获取所有启用的疫苗列表
 */
export function getEnabledVaccines() {
  return request({
    url: '/api/vaccine/enabled',
    method: 'get'
  })
}

/**
 * 根据疫苗类型查询
 */
export function getVaccinesByType(vaccineType) {
  return request({
    url: `/api/vaccine/type/${vaccineType}`,
    method: 'get'
  })
}

/**
 * 添加疫苗
 */
export function addVaccine(data) {
  return request({
    url: '/api/vaccine/add',
    method: 'post',
    data
  })
}

/**
 * 修改疫苗信息
 */
export function updateVaccine(id, data) {
  return request({
    url: `/api/vaccine/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除疫苗
 */
export function deleteVaccine(id) {
  return request({
    url: `/api/vaccine/${id}`,
    method: 'delete'
  })
}

/**
 * 获取疫苗详情
 */
export function getVaccineDetail(id) {
  return request({
    url: `/api/vaccine/${id}`,
    method: 'get'
  })
}

/**
 * 获取所有疫苗列表（不分页）
 */
export function getVaccineList() {
  return request({
    url: '/api/vaccine/list',
    method: 'get'
  })
}

/**
 * 根据疫苗ID和剂次获取批次号
 * @param {number} vaccineId - 疫苗ID
 * @param {number} doseNumber - 剂次
 */
export function getVaccineBatch(vaccineId, doseNumber) {
  return request({
    url: '/api/vaccine/batch',
    method: 'get',
    params: { vaccineId, doseNumber }
  })
}

