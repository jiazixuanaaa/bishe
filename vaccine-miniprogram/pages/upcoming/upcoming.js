// pages/upcoming/upcoming.js
const { getChildActivePlan } = require('../../api/plan')
const { calculateAge } = require('../../utils/util')

Page({
  data: {
    loading: true,
    child: null,
    upcomingVaccines: []
  },

  onLoad(options) {
    // 获取当前儿童信息
    const app = getApp()
    const currentChild = app.getCurrentChild()

    if (!currentChild) {
      wx.showToast({
        title: '请先选择儿童',
        icon: 'none'
      })
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
      return
    }

    this.setData({
      child: {
        ...currentChild,
        ageText: calculateAge(currentChild.birthDate)
      }
    })

    this.loadUpcomingVaccines()
  },

  // 加载近期待接种疫苗
  async loadUpcomingVaccines() {
    this.setData({ loading: true })

    try {
      const childId = this.data.child.id
      const planData = await getChildActivePlan(childId)

      if (planData && planData.items && planData.items.length > 0) {
        // 筛选待接种的疫苗项（status === 0）
        const pendingItems = planData.items.filter(item => item.status === 0)
        const today = new Date()
        today.setHours(0, 0, 0, 0)

        const formattedPlans = pendingItems.map(item => {
          const suggestedDate = item.suggestedDate
          let daysLeft = null
          let statusText = ''
          let statusType = 'warning'

          if (suggestedDate) {
            const targetDate = new Date(suggestedDate)
            targetDate.setHours(0, 0, 0, 0)
            daysLeft = Math.floor((targetDate - today) / (1000 * 60 * 60 * 24))

            if (daysLeft > 0) {
              statusText = `还有${daysLeft}天`
              statusType = 'primary'
            } else if (daysLeft < 0) {
              statusText = `已逾期${-daysLeft}天`
              statusType = 'danger'
            } else {
              statusText = '今天'
              statusType = 'warning'
            }
          }

          return {
            ...item,
            suggestedDate: suggestedDate,
            daysLeft: daysLeft,
            statusText: statusText,
            statusType: statusType,
            vaccineTypeText: item.vaccineType === 1 ? '一类疫苗' : '二类疫苗'
          }
        })

        // 按建议接种日期排序
        formattedPlans.sort((a, b) => (a.daysLeft || 999) - (b.daysLeft || 999))

        this.setData({
          upcomingVaccines: formattedPlans,
          loading: false
        })
      } else {
        this.setData({
          upcomingVaccines: [],
          loading: false
        })
      }
    } catch (error) {
      console.error('加载近期待接种疫苗失败:', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
      this.setData({
        upcomingVaccines: [],
        loading: false
      })
    }
  },

  // 预约接种
  handleAppointment(e) {
    const vaccine = e.currentTarget.dataset.vaccine
    wx.navigateTo({
      url: `/pages/appointment/clinic/clinic?vaccineId=${vaccine.vaccineId}&vaccineName=${vaccine.vaccineName}&doseNumber=${vaccine.doseNumber || 1}`
    })
  },

  // 查看完整接种计划
  goToFullPlan() {
    wx.navigateTo({
      url: `/pages/plan/plan?childId=${this.data.child.id}`
    })
  }
})
