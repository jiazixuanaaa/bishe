const { getChildRecordsGrouped } = require('../../api/record')
const { getParentAppointments } = require('../../api/appointment')
const { getChildActivePlan } = require('../../api/plan')
const { getChildList } = require('../../api/child')
const { cancelAppointment } = require('../../api/appointment')

Page({
  data: {
    currentChild: null,
    year: 0,
    month: 0,
    weekdays: ['日', '一', '二', '三', '四', '五', '六'],
    days: [],
    selectedDate: '',
    selectedDetails: [],
    // 数据源
    vaccinatedDates: {},  // { 'YYYY-MM-DD': [records] }
    appointmentDates: {}, // { 'YYYY-MM-DD': [appointments] }
    overdueDates: {},     // { 'YYYY-MM-DD': [items] }
    soonDates: {},        // { 'YYYY-MM-DD': [items] }
    // 底部预约列表
    pendingAppointments: [],
    // 当月统计
    monthStats: { vaccinated: 0, appointment: 0, overdue: 0, soon: 0 },
    // 当月事件列表
    monthEvents: []
  },

  onLoad() {
    const now = new Date()
    this.setData({ year: now.getFullYear(), month: now.getMonth() + 1 })
  },

  onShow() {
    this.loadChild()
  },

  async loadChild() {
    const app = getApp()
    if (!app.checkLogin()) return
    let child = app.getCurrentChild()
    if (!child) {
      try {
        const userInfo = app.globalData.userInfo
        if (userInfo && userInfo.id) {
          const children = await getChildList(userInfo.id)
          if (children && children.length > 0) {
            child = children[0]
            app.setCurrentChild(child)
          }
        }
      } catch (e) { console.error(e) }
    }
    this.setData({ currentChild: child, selectedDate: '', selectedDetails: [], vaccinatedDates: {}, appointmentDates: {}, overdueDates: {}, soonDates: {}, pendingAppointments: [] })
    if (child) this.loadAllData()
  },

  async loadAllData() {
    const child = this.data.currentChild
    if (!child) return
    wx.showLoading({ title: '加载中' })
    try {
      const app = getApp()
      const parentId = app.globalData.userInfo.id
      const [records, appointments, planData] = await Promise.all([
        getChildRecordsGrouped(child.id).catch(() => null),
        getParentAppointments(parentId).catch(() => []),
        getChildActivePlan(child.id).catch(() => null)
      ])

      // 已接种日期（从接种记录取）
      const vaccinatedDates = {}
      if (records) {
        // 结构: { plans: [{ records: [...] }], outsideRecords: [...] }
        const planRecords = (records.plans || []).reduce((arr, p) => arr.concat(p.records || []), [])
        const outside = records.outsideRecords || []
        planRecords.concat(outside).forEach(item => {
          const dateStr = item.vaccinationDate || item.vaccinateDate
          if (dateStr) {
            const d = dateStr.substring(0, 10)
            if (!vaccinatedDates[d]) vaccinatedDates[d] = []
            vaccinatedDates[d].push(item)
          }
        })
      }

      // 预约日期（只显示当前儿童的）
      const appointmentDates = {}
      const pendingAppointments = []
      const appts = (appointments || []).filter(a => a.childId === child.id)
      appts.forEach(a => {
        if (a.appointmentDate) {
          const d = a.appointmentDate.substring(0, 10)
          if (!appointmentDates[d]) appointmentDates[d] = []
          appointmentDates[d].push(a)
        }
        if (a.status === 0 || a.status === 1) pendingAppointments.push(a)
      })

      // 逾期 & 即将到期
      const overdueDates = {}
      const soonDates = {}
      if (planData && planData.items) {
        const today = new Date()
        today.setHours(0, 0, 0, 0)
        planData.items.filter(i => i.status === 0 && i.suggestedDate).forEach(item => {
          const d = item.suggestedDate.substring(0, 10)
          const target = new Date(d)
          target.setHours(0, 0, 0, 0)
          const diff = Math.floor((target - today) / 86400000)
          if (diff < 0) {
            if (!overdueDates[d]) overdueDates[d] = []
            overdueDates[d].push(item)
          } else if (diff <= 7) {
            if (!soonDates[d]) soonDates[d] = []
            soonDates[d].push(item)
          }
        })
      }

      this.setData({ vaccinatedDates, appointmentDates, overdueDates, soonDates, pendingAppointments })
      this.buildCalendar()
    } catch (e) {
      console.error('加载日历数据失败:', e)
    } finally {
      wx.hideLoading()
    }
  },

  buildCalendar() {
    const { year, month, vaccinatedDates, appointmentDates, overdueDates, soonDates } = this.data
    const firstDay = new Date(year, month - 1, 1).getDay()
    const daysInMonth = new Date(year, month, 0).getDate()
    const prevDays = new Date(year, month - 1, 0).getDate()
    const days = []

    // 上月填充
    for (let i = firstDay - 1; i >= 0; i--) {
      days.push({ day: prevDays - i, current: false, dateStr: '' })
    }
    // 本月
    const today = new Date()
    const todayStr = `${today.getFullYear()}-${String(today.getMonth()+1).padStart(2,'0')}-${String(today.getDate()).padStart(2,'0')}`
    for (let d = 1; d <= daysInMonth; d++) {
      const dateStr = `${year}-${String(month).padStart(2,'0')}-${String(d).padStart(2,'0')}`
      const dots = []
      if (vaccinatedDates[dateStr]) dots.push('green')
      if (appointmentDates[dateStr]) dots.push('blue')
      if (overdueDates[dateStr]) dots.push('red')
      if (soonDates[dateStr]) dots.push('orange')
      days.push({ day: d, current: true, dateStr, isToday: dateStr === todayStr, dots })
    }
    // 下月填充
    const remain = 42 - days.length
    for (let i = 1; i <= remain; i++) {
      days.push({ day: i, current: false, dateStr: '' })
    }
    this.setData({ days })
    this.buildMonthStats()
  },

  buildMonthStats() {
    const { year, month, vaccinatedDates, appointmentDates, overdueDates, soonDates } = this.data
    const prefix = `${year}-${String(month).padStart(2, '0')}`
    let vaccinated = 0, appointment = 0, overdue = 0, soon = 0
    const monthEvents = []

    const scan = (map, type, label, color) => {
      Object.keys(map).forEach(d => {
        if (d.startsWith(prefix)) {
          map[d].forEach(item => {
            if (type === 'vaccinated') vaccinated++
            else if (type === 'appointment') appointment++
            else if (type === 'overdue') overdue++
            else soon++
            monthEvents.push({ date: d, type, label, color, name: item.vaccineName || item.name || '未知', info: item.clinicName || (item.doseNumber ? `第${item.doseNumber}剂` : '') })
          })
        }
      })
    }
    scan(vaccinatedDates, 'vaccinated', '已接种', '#07c160')
    scan(appointmentDates, 'appointment', '有预约', '#1989fa')
    scan(overdueDates, 'overdue', '已逾期', '#ee0a24')
    scan(soonDates, 'soon', '即将到期', '#ff976a')

    monthEvents.sort((a, b) => a.date.localeCompare(b.date))
    this.setData({ monthStats: { vaccinated, appointment, overdue, soon }, monthEvents })
  },

  prevMonth() {
    let { year, month } = this.data
    month--
    if (month < 1) { month = 12; year-- }
    this.setData({ year, month, selectedDate: '', selectedDetails: [] })
    this.buildCalendar()
  },

  nextMonth() {
    let { year, month } = this.data
    month++
    if (month > 12) { month = 1; year++ }
    this.setData({ year, month, selectedDate: '', selectedDetails: [] })
    this.buildCalendar()
  },

  onDayTap(e) {
    const { datestr } = e.currentTarget.dataset
    if (!datestr) return
    const details = []
    const { vaccinatedDates, appointmentDates, overdueDates, soonDates } = this.data
    if (vaccinatedDates[datestr]) {
      vaccinatedDates[datestr].forEach(r => details.push({ type: 'vaccinated', label: '已接种', color: '#07c160', name: r.vaccineName || r.name, info: `第${r.doseNumber || '?'}剂` }))
    }
    if (appointmentDates[datestr]) {
      appointmentDates[datestr].forEach(a => details.push({ type: 'appointment', label: '有预约', color: '#1989fa', name: a.vaccineName, info: a.clinicName || '' }))
    }
    if (overdueDates[datestr]) {
      overdueDates[datestr].forEach(i => details.push({ type: 'overdue', label: '已逾期', color: '#ee0a24', name: i.vaccineName, info: `第${i.doseNumber || '?'}剂` }))
    }
    if (soonDates[datestr]) {
      soonDates[datestr].forEach(i => details.push({ type: 'soon', label: '即将到期', color: '#ff976a', name: i.vaccineName, info: `第${i.doseNumber || '?'}剂` }))
    }
    this.setData({ selectedDate: this.data.selectedDate === datestr ? '' : datestr, selectedDetails: details })
  },

  switchChild() {
    const app = getApp()
    app.globalData.childSelectMode = true
    wx.navigateTo({ url: '/pages/child/list/list' })
  },

  async handleCancelAppointment(e) {
    const { id } = e.currentTarget.dataset
    try {
      await new Promise((resolve, reject) => {
        wx.showModal({
          title: '提示', content: '确定取消该预约吗？',
          success: res => res.confirm ? resolve() : reject(),
          fail: reject
        })
      })
      await cancelAppointment(id, '用户主动取消')
      wx.showToast({ title: '已取消', icon: 'success' })
      this.loadAllData()
    } catch (e) { /* cancelled */ }
  }
})
