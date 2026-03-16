// pages/appointment-record/index.js
const appointmentApi = require('../../api/appointment')

Page({
  data: {
    activeTab: 0,
    appointmentList: [],
    overdueTimer: null
  },

  onShow() {
    this.loadAppointmentList()
    // 启动逾期时间更新定时器
    this.startOverdueTimer()
  },

  onHide() {
    this.stopOverdueTimer()
  },

  onUnload() {
    this.stopOverdueTimer()
  },

  // 启动逾期时间更新定时器
  startOverdueTimer() {
    this.stopOverdueTimer()
    // 每分钟更新一次逾期时间
    this.data.overdueTimer = setInterval(() => {
      this.updateOverdueTimes()
    }, 60000)
  },

  // 停止定时器
  stopOverdueTimer() {
    if (this.data.overdueTimer) {
      clearInterval(this.data.overdueTimer)
      this.data.overdueTimer = null
    }
  },

  // 更新逾期时间显示
  updateOverdueTimes() {
    const appointmentList = this.data.appointmentList.map(item => {
      if (item.status === 5) {
        return {
          ...item,
          overdueText: this.calculateOverdueTime(item.appointmentDate, item.timeSlot)
        }
      }
      return item
    })
    this.setData({ appointmentList })
  },

  // 计算逾期时长
  calculateOverdueTime(appointmentDate, timeSlot) {
    if (!appointmentDate) return ''

    // 解析预约日期和时间
    let appointmentDateTime
    if (timeSlot && timeSlot.includes('-')) {
      const endTimeStr = timeSlot.split('-')[1].trim()
      appointmentDateTime = new Date(`${appointmentDate} ${endTimeStr}`)
    } else {
      appointmentDateTime = new Date(`${appointmentDate} 23:59:59`)
    }

    const now = new Date()
    const diffMs = now - appointmentDateTime

    if (diffMs <= 0) return ''

    const diffMinutes = Math.floor(diffMs / (1000 * 60))
    const diffHours = Math.floor(diffMs / (1000 * 60 * 60))
    const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24))

    if (diffDays > 0) {
      const remainHours = diffHours % 24
      if (remainHours > 0) {
        return `已逾期 ${diffDays}天${remainHours}小时`
      }
      return `已逾期 ${diffDays}天`
    } else if (diffHours > 0) {
      const remainMinutes = diffMinutes % 60
      if (remainMinutes > 0) {
        return `已逾期 ${diffHours}小时${remainMinutes}分钟`
      }
      return `已逾期 ${diffHours}小时`
    } else {
      return `已逾期 ${diffMinutes}分钟`
    }
  },

  // 切换标签
  onTabChange(e) {
    this.setData({
      activeTab: e.detail.index
    })
    this.loadAppointmentList()
  },

  // 加载预约列表
  async loadAppointmentList() {
    try {
      const app = getApp()
      const userInfo = app.globalData.userInfo

      if (!userInfo) {
        return
      }

      // 根据activeTab获取对应状态的预约
      // 数据库状态定义：1-待接种, 2-已完成, 3-已取消, 5-已逾期
      // activeTab: 0-全部, 1-待接种(1), 2-已完成(2), 3-已取消(3), 4-已逾期(5)
      let status = null
      if (this.data.activeTab === 1) {
        status = 1  // 待接种
      } else if (this.data.activeTab === 2) {
        status = 2  // 已完成
      } else if (this.data.activeTab === 3) {
        status = 3  // 已取消
      } else if (this.data.activeTab === 4) {
        status = 5  // 已逾期
      }

      const list = await appointmentApi.getParentAppointments(userInfo.id, status)

      // 处理列表数据，添加逾期时间显示
      const processedList = (list || []).map(item => {
        if (item.status === 5) {
          return {
            ...item,
            overdueText: this.calculateOverdueTime(item.appointmentDate, item.timeSlot)
          }
        }
        return item
      })

      this.setData({
        appointmentList: processedList
      })
    } catch (error) {
      console.error('加载预约列表失败:', error)
      this.setData({
        appointmentList: []
      })
    }
  },

  // 取消预约
  handleCancel(e) {
    const id = e.currentTarget.dataset.id

    wx.showModal({
      title: '提示',
      content: '确定要取消预约吗？',
      confirmText: '确定',
      cancelText: '取消',
      success: async (res) => {
        if (res.confirm) {
          try {
            await appointmentApi.cancelAppointment(id, '用户主动取消')
            wx.showToast({
              title: '取消成功',
              icon: 'success'
            })
            setTimeout(() => {
              this.loadAppointmentList()
            }, 1000)
          } catch (error) {
            console.error('取消预约失败:', error)
          }
        }
      }
    })
  },

  // 重新预约（用于逾期的预约）
  handleRebook(e) {
    const item = e.currentTarget.dataset.item
    // 直接跳转到门诊选择页面，带上逾期预约的疫苗信息
    wx.navigateTo({
      url: `/pages/appointment/clinic/clinic?vaccineId=${item.vaccineId}&vaccineName=${encodeURIComponent(item.vaccineName)}&vaccineType=${item.vaccineType || 1}&vaccinePrice=${item.vaccinePrice || 0}&doseNumber=${item.doseNumber || 1}&childId=${item.childId}&childName=${encodeURIComponent(item.childName)}`
    })
  },

  // 新建预约
  goToAddAppointment() {
    const app = getApp()
    const currentChild = app.getCurrentChild()

    if (!currentChild) {
      wx.showToast({
        title: '请先选择儿童',
        icon: 'none'
      })
      setTimeout(() => {
        wx.navigateTo({
          url: '/pages/child/list/list'
        })
      }, 1500)
      return
    }

    // 跳转到疫苗选择页面
    wx.navigateTo({
      url: '/pages/appointment/vaccine/vaccine'
    })
  }
})
