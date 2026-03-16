// 疫苗相关API
const { get } = require('../utils/request')

// 获取启用的疫苗列表
const getEnabledVaccines = () => {
  return get('/vaccine/enabled')
}

module.exports = {
  getEnabledVaccines
}
