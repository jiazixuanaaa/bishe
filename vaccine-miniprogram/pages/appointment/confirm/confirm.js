// pages/appointment/confirm/confirm.js
const appointmentApi = require('../../../api/appointment')

Page({
  data: {
    vaccineId: null,
    vaccineName: '',
    vaccineType: 1,
    vaccinePrice: 0,
    doseNumber: 1,
    clinicId: null,
    clinicName: '',
    appointmentDate: '',
    timeSlot: '',
    currentChild: null,
    loading: false,
    showPayDialog: false,
    isRebook: false  // 是否是重新预约
  },

  onLoad(options) {
    const app = getApp()

    // 检查是否是重新预约场景（带有childId和childName参数）
    if (options.childId && options.childName) {
      // 重新预约场景，使用URL传递的儿童信息
      const rebookChild = {
        id: options.childId,
        childName: decodeURIComponent(options.childName)
      }

      this.setData({
        currentChild: rebookChild,
        isRebook: true,
        vaccineId: options.vaccineId,
        vaccineName: decodeURIComponent(options.vaccineName || ''),
        vaccineType: parseInt(options.vaccineType) || 1,
        vaccinePrice: parseFloat(options.vaccinePrice) || 0,
        doseNumber: parseInt(options.doseNumber) || 1,
        clinicId: options.clinicId,
        clinicName: decodeURIComponent(options.clinicName || ''),
        appointmentDate: options.appointmentDate,
        timeSlot: decodeURIComponent(options.timeSlot || '')
      })
    } else {
      // 正常预约场景，使用当前选中的儿童
      const currentChild = app.getCurrentChild()

      if (!currentChild) {
        wx.showToast({
          title: '请先选择儿童',
          icon: 'none'
        })
        setTimeout(() => {
          wx.navigateBack({ delta: 3 })
        }, 1500)
        return
      }

      this.setData({
        currentChild,
        isRebook: false,
        vaccineId: options.vaccineId,
        vaccineName: decodeURIComponent(options.vaccineName || ''),
        vaccineType: parseInt(options.vaccineType) || 1,
        vaccinePrice: parseFloat(options.vaccinePrice) || 0,
        doseNumber: parseInt(options.doseNumber) || 1,
        clinicId: options.clinicId,
        clinicName: decodeURIComponent(options.clinicName || ''),
        appointmentDate: options.appointmentDate,
        timeSlot: decodeURIComponent(options.timeSlot || '')
      })
    }
  },

  // 提交预约
  async handleSubmit() {
    if (this.data.loading) return

    // 如果是二类疫苗（自费），弹出模拟支付
    if (this.data.vaccineType === 2) {
      this.setData({ showPayDialog: true })
      return
    }

    // 一类疫苗直接提交
    await this.submitAppointment()
  },

  // 模拟支付确认
  async onPayConfirm() {
    this.setData({ showPayDialog: false })

    // 模拟支付过程
    wx.showLoading({ title: '支付中...' })

    // 模拟支付延迟
    await new Promise(resolve => setTimeout(resolve, 1500))

    wx.hideLoading()
    wx.showToast({
      title: '支付成功',
      icon: 'success',
      duration: 1000
    })

    // 支付成功后提交预约
    setTimeout(async () => {
      await this.submitAppointment()
    }, 1000)
  },

  // 取消支付
  onPayCancel() {
    this.setData({ showPayDialog: false })
    wx.showToast({
      title: '已取消支付',
      icon: 'none'
    })
  },

  // 提交预约到后端
  async submitAppointment() {
    try {
      this.setData({ loading: true })

      const data = {
        childId: parseInt(this.data.currentChild.id),
        clinicId: parseInt(this.data.clinicId),
        vaccineId: parseInt(this.data.vaccineId),
        slotId: null,
        appointmentDate: this.data.appointmentDate,
        timeSlot: this.data.timeSlot,
        doseNumber: this.data.doseNumber,
        remark: this.data.isRebook ? '逾期重新预约' : ''
      }

      await appointmentApi.createAppointment(data)

      wx.showToast({
        title: '预约成功',
        icon: 'success'
      })

      setTimeout(() => {
        // 重新预约成功后返回预约列表
        wx.navigateTo({
          url: '/pages/appointment/list/list'
        })
      }, 1500)

    } catch (error) {
      console.error('预约失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  }
})
