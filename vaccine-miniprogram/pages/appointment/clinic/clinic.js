// pages/appointment/clinic/clinic.js
const clinicApi = require('../../../api/clinic')

Page({
  data: {
    vaccineId: null,
    vaccineName: '',
    vaccineType: 1,
    vaccinePrice: 0,
    doseNumber: 1,
    childId: null,
    childName: '',
    clinicList: []
  },

  onLoad(options) {
    if (options.vaccineId && options.vaccineName) {
      this.setData({
        vaccineId: options.vaccineId,
        vaccineName: decodeURIComponent(options.vaccineName),
        vaccineType: parseInt(options.vaccineType) || 1,
        vaccinePrice: parseFloat(options.vaccinePrice) || 0,
        doseNumber: parseInt(options.doseNumber) || 1,
        childId: options.childId || null,
        childName: options.childName ? decodeURIComponent(options.childName) : ''
      })
    }

    this.loadClinicList()
  },

  // 加载门诊列表
  async loadClinicList() {
    try {
      const list = await clinicApi.getEnabledClinics()
      this.setData({
        clinicList: list || []
      })
    } catch (error) {
      console.error('加载门诊列表失败:', error)
      this.setData({
        clinicList: []
      })
    }
  },

  // 选择门诊
  selectClinic(e) {
    const clinic = e.currentTarget.dataset.clinic

    // 构建URL参数
    let url = `/pages/appointment/slot/slot?vaccineId=${this.data.vaccineId}&vaccineName=${encodeURIComponent(this.data.vaccineName)}&vaccineType=${this.data.vaccineType}&vaccinePrice=${this.data.vaccinePrice}&doseNumber=${this.data.doseNumber}&clinicId=${clinic.id}&clinicName=${encodeURIComponent(clinic.clinicName)}`

    // 如果有指定儿童信息（重新预约场景），添加到URL
    if (this.data.childId) {
      url += `&childId=${this.data.childId}&childName=${encodeURIComponent(this.data.childName)}`
    }

    wx.navigateTo({ url })
  }
})

