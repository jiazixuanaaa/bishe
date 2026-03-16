// 门诊相关API
const { get } = require('../utils/request')

// 获取所有启用的门诊列表
const getEnabledClinics = () => {
  return get('/clinic/enabled')
}

// 根据区域查询门诊
const getClinicsByArea = (province, city, district) => {
  let url = '/clinic/area?'
  if (province) url += `province=${province}&`
  if (city) url += `city=${city}&`
  if (district) url += `district=${district}`
  return get(url)
}

// 获取门诊详情
const getClinicDetail = (clinicId) => {
  return get(`/clinic/${clinicId}`)
}

module.exports = {
  getEnabledClinics,
  getClinicsByArea,
  getClinicDetail
}



