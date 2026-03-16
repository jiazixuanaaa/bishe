const { get } = require('../utils/request')

/**
 * 查询门诊的疫苗库存列表
 */
function getClinicStock(clinicId) {
  return get(`/inventory/clinic/${clinicId}`)
}

/**
 * 查询指定门诊和疫苗的库存
 */
function getVaccineStock(clinicId, vaccineId) {
  return get(`/inventory/clinic/${clinicId}/vaccine/${vaccineId}`)
}

/**
 * 检查库存是否充足
 */
function checkStockAvailable(clinicId, vaccineId, quantity = 1) {
  return get('/inventory/check', {
    clinicId,
    vaccineId,
    quantity
  })
}

/**
 * 查询所有门诊的库存汇总
 */
function getAllStock() {
  return get('/inventory/all')
}

module.exports = {
  getClinicStock,
  getVaccineStock,
  checkStockAvailable,
  getAllStock
}
