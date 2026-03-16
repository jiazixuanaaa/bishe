// pages/staff/vaccination/vaccination.js
const recordApi = require('../../../api/record')
const appointmentApi = require('../../../api/appointment')

Page({
  data: {
    loading: false,
    appointment: null, // 预约信息

    // 收费信息
    paymentAmount: '', // 实际收费金额
    referencePrice: 0, // 参考价格

    // 接种信息
    batchNumber: '', // 疫苗批号
    injectionSite: '左上臂', // 接种部位
    reaction: '无', // 不良反应
    remark: '', // 备注
    nextDoseDate: '', // 下一针日期

    // 选项
    injectionSites: ['左上臂', '右上臂', '左大腿', '右大腿', '臀部'],
    reactions: ['无', '发热', '红肿', '疼痛', '其他']
  },

  onLoad(options) {
    if (options.appointmentId) {
      this.loadAppointmentDetail(options.appointmentId)
    }
  },

  // 加载预约详情
  async loadAppointmentDetail(appointmentId) {
    this.setData({ loading: true })

    try {
      const appointment = await appointmentApi.getAppointmentDetail(appointmentId)

      // 自动填充参考价格
      const referencePrice = appointment.vaccinePrice || 0

      // 自动计算下一针日期（如果有间隔天数）
      let nextDoseDate = ''
      if (appointment.intervalDays && appointment.doseNumber < appointment.totalDoses) {
        const today = new Date()
        const nextDate = new Date(today.getTime() + appointment.intervalDays * 24 * 60 * 60 * 1000)
        nextDoseDate = this.formatDate(nextDate)
      }

      this.setData({
        appointment,
        referencePrice,
        paymentAmount: referencePrice.toString(),
        nextDoseDate,
        loading: false
      })
    } catch (error) {
      console.error('加载预约详情失败:', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
      this.setData({ loading: false })
    }
  },

  // 格式化日期
  formatDate(date) {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  },

  // 输入收费金额
  onPaymentAmountInput(e) {
    this.setData({
      paymentAmount: e.detail.value
    })
  },

  // 使用参考价格
  useReferencePrice() {
    this.setData({
      paymentAmount: this.data.referencePrice.toString()
    })
  },

  // 输入批号
  onBatchNumberInput(e) {
    this.setData({
      batchNumber: e.detail.value
    })
  },

  // 选择接种部位
  onInjectionSiteChange(e) {
    this.setData({
      injectionSite: this.data.injectionSites[e.detail.value]
    })
  },

  // 选择不良反应
  onReactionChange(e) {
    this.setData({
      reaction: this.data.reactions[e.detail.value]
    })
  },

  // 输入备注
  onRemarkInput(e) {
    this.setData({
      remark: e.detail.value
    })
  },

  // 选择下一针日期
  onNextDoseDateChange(e) {
    this.setData({
      nextDoseDate: e.detail.value
    })
  },

  // 提交接种记录
  async submitRecord() {
    const { appointment, paymentAmount, batchNumber, injectionSite, reaction, remark, nextDoseDate } = this.data

    // 验证必填项
    if (!batchNumber) {
      wx.showToast({
        title: '请输入疫苗批号',
        icon: 'none'
      })
      return
    }

    if (!paymentAmount || parseFloat(paymentAmount) < 0) {
      wx.showToast({
        title: '请输入正确的收费金额',
        icon: 'none'
      })
      return
    }

    wx.showLoading({ title: '提交中...' })

    try {
      const today = new Date()
      const recordData = {
        appointmentId: appointment.id,
        childId: appointment.childId,
        vaccineId: appointment.vaccineId,
        doseNumber: appointment.doseNumber,
        batchNumber,
        vaccinationDate: this.formatDate(today),
        vaccinationTime: `${String(today.getHours()).padStart(2, '0')}:${String(today.getMinutes()).padStart(2, '0')}:00`,
        clinicId: appointment.clinicId,
        injectionSite,
        reaction,
        remark,
        nextDoseDate: nextDoseDate || null,
        status: 1, // 正常接种
        paymentAmount: parseFloat(paymentAmount) // 同时提交收费金额
      }

      await recordApi.addRecord(recordData)

      wx.hideLoading()
      wx.showToast({
        title: '登记成功',
        icon: 'success'
      })

      // 延迟返回
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
    } catch (error) {
      wx.hideLoading()
      console.error('提交失败:', error)
      wx.showToast({
        title: error.message || '提交失败',
        icon: 'none'
      })
    }
  }
})
