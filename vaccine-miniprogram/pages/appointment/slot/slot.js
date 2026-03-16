// pages/appointment/slot/slot.js
Page({
  data: {
    vaccineId: null,
    vaccineName: '',
    vaccineType: 1,
    vaccinePrice: 0,
    doseNumber: 1,
    clinicId: null,
    clinicName: '',
    childId: null,
    childName: '',
    selectedDate: '',
    selectedSlot: '',
    showDatePicker: false,
    showSlotPicker: false,
    minDate: new Date().getTime(),
    maxDate: new Date(new Date().getTime() + 90 * 24 * 60 * 60 * 1000).getTime(), // 未来90天
    currentDate: new Date().getTime(),
    // 所有可用时间段
    allTimeSlots: [
      { text: '08:00-09:00', value: '08:00-09:00', startHour: 8 },
      { text: '09:00-10:00', value: '09:00-10:00', startHour: 9 },
      { text: '10:00-11:00', value: '10:00-11:00', startHour: 10 },
      { text: '11:00-12:00', value: '11:00-12:00', startHour: 11 },
      { text: '14:00-15:00', value: '14:00-15:00', startHour: 14 },
      { text: '15:00-16:00', value: '15:00-16:00', startHour: 15 },
      { text: '16:00-17:00', value: '16:00-17:00', startHour: 16 }
    ],
    timeSlots: [] // 过滤后的时间段
  },

  onLoad(options) {
    if (options.vaccineId) this.setData({ vaccineId: options.vaccineId })
    if (options.vaccineName) this.setData({ vaccineName: decodeURIComponent(options.vaccineName) })
    if (options.vaccineType) this.setData({ vaccineType: parseInt(options.vaccineType) || 1 })
    if (options.vaccinePrice) this.setData({ vaccinePrice: parseFloat(options.vaccinePrice) || 0 })
    if (options.doseNumber) this.setData({ doseNumber: parseInt(options.doseNumber) || 1 })
    if (options.clinicId) this.setData({ clinicId: options.clinicId })
    if (options.clinicName) this.setData({ clinicName: decodeURIComponent(options.clinicName) })
    if (options.childId) this.setData({ childId: options.childId })
    if (options.childName) this.setData({ childName: decodeURIComponent(options.childName) })
  },

  // 显示日期选择器
  showDatePicker() {
    this.setData({ showDatePicker: true })
  },

  // 关闭日期选择器
  closeDatePicker() {
    this.setData({ showDatePicker: false })
  },

  // 确认日期
  onDateConfirm(e) {
    const date = new Date(e.detail)
    const dateStr = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`

    // 过滤时间段
    const filteredSlots = this.filterTimeSlots(dateStr)

    this.setData({
      selectedDate: dateStr,
      selectedSlot: '', // 清空之前选择的时间段
      timeSlots: filteredSlots,
      showDatePicker: false
    })
  },

  // 根据日期过滤时间段
  filterTimeSlots(dateStr) {
    const now = new Date()
    const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`

    // 如果不是今天，返回所有时间段
    if (dateStr !== today) {
      return this.data.allTimeSlots.map(slot => ({
        text: slot.text,
        value: slot.value
      }))
    }

    // 如果是今天，过滤掉已经过去的时间段
    const currentHour = now.getHours()
    const currentMinute = now.getMinutes()

    return this.data.allTimeSlots
      .filter(slot => {
        // 如果当前时间已经超过该时间段的开始时间，则过滤掉
        // 预留30分钟提前量，比如现在8:30，则8:00-9:00的时间段不再显示
        return slot.startHour > currentHour || (slot.startHour === currentHour && currentMinute < 30)
      })
      .map(slot => ({
        text: slot.text,
        value: slot.value
      }))
  },

  // 显示时间段选择器
  showSlotPicker() {
    if (!this.data.selectedDate) {
      wx.showToast({
        title: '请先选择日期',
        icon: 'none'
      })
      return
    }

    // 检查是否有可用时间段
    if (this.data.timeSlots.length === 0) {
      wx.showToast({
        title: '该日期无可用时间段，请选择其他日期',
        icon: 'none'
      })
      return
    }

    this.setData({ showSlotPicker: true })
  },

  // 关闭时间段选择器
  closeSlotPicker() {
    this.setData({ showSlotPicker: false })
  },

  // 确认时间段
  onSlotConfirm(e) {
    const { value } = e.detail
    this.setData({
      selectedSlot: value.value,
      showSlotPicker: false
    })
  },

  // 确认预约
  handleConfirm() {
    if (!this.data.selectedDate) {
      wx.showToast({
        title: '请选择日期',
        icon: 'none'
      })
      return
    }

    if (!this.data.selectedSlot) {
      wx.showToast({
        title: '请选择时间段',
        icon: 'none'
      })
      return
    }

    // 构建URL参数
    let url = `/pages/appointment/confirm/confirm?vaccineId=${this.data.vaccineId}&vaccineName=${encodeURIComponent(this.data.vaccineName)}&vaccineType=${this.data.vaccineType}&vaccinePrice=${this.data.vaccinePrice}&doseNumber=${this.data.doseNumber}&clinicId=${this.data.clinicId}&clinicName=${encodeURIComponent(this.data.clinicName)}&appointmentDate=${this.data.selectedDate}&timeSlot=${encodeURIComponent(this.data.selectedSlot)}`

    // 如果有指定儿童信息（重新预约场景），添加到URL
    if (this.data.childId) {
      url += `&childId=${this.data.childId}&childName=${encodeURIComponent(this.data.childName)}`
    }

    wx.navigateTo({ url })
  }
})

