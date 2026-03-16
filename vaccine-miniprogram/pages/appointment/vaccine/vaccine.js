// pages/appointment/vaccine/vaccine.js
const vaccineApi = require('../../../api/vaccine')

Page({
  data: {
    vaccineList: []
  },

  onLoad() {
    this.loadVaccineList()
  },

  // 加载疫苗列表
  async loadVaccineList() {
    try {
      const list = await vaccineApi.getEnabledVaccines()
      this.setData({
        vaccineList: list || []
      })
    } catch (error) {
      console.error('加载疫苗列表失败:', error)
      this.setData({
        vaccineList: []
      })
    }
  },

  // 选择疫苗
  selectVaccine(e) {
    const vaccine = e.currentTarget.dataset.vaccine

    // 跳转到选择门诊页面，传递疫苗信息包括价格和类型
    wx.navigateTo({
      url: `/pages/appointment/clinic/clinic?vaccineId=${vaccine.id}&vaccineName=${encodeURIComponent(vaccine.vaccineName)}&vaccineType=${vaccine.vaccineType}&vaccinePrice=${vaccine.price || 0}`
    })
  }
})
