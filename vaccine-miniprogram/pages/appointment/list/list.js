// pages/appointment/list/list.js
const planApi = require('../../../api/plan')
const { calculateAge } = require('../../../utils/util')

Page({
  data: {
    loading: true,
    currentChild: null,
    pendingVaccines: []
  },

  onShow() {
    this.loadData()
  },

  async loadData() {
    this.setData({ loading: true })

    const app = getApp()
    const currentChild = app.getCurrentChild()

    if (!currentChild) {
      this.setData({
        currentChild: null,
        pendingVaccines: [],
        loading: false
      })
      return
    }

    this.setData({
      currentChild: {
        ...currentChild,
        ageText: calculateAge(currentChild.birthDate)
      }
    })
    await this.loadPendingVaccines(currentChild)
    this.setData({ loading: false })
  },

  async loadPendingVaccines(child) {
    try {
      const app = getApp()
      const userInfo = app.globalData.userInfo

      if (!userInfo) {
        return
      }

      const data = await planApi.getChildrenPurchasedPlans(userInfo.id)
      const childData = (data || []).find(item => item.child.id === child.id)

      if (!childData || !childData.plans || childData.plans.length === 0) {
        this.setData({ pendingVaccines: [] })
        return
      }

      const activePlan = childData.plans.find(p => p.status === 1)

      if (!activePlan) {
        this.setData({ pendingVaccines: [] })
        return
      }

      const planDetail = await planApi.getPlanDetailWithItems(activePlan.id)

      const pendingItems = (planDetail.items || [])
        .filter(item => item.status === 0)
        .map(item => {
          const suggestedAgeText = this.formatAge(item.suggestedMonth)
          const isOverdue = this.checkOverdue(child.ageInMonths, item.suggestedMonth, item.maxMonth)
          const isUpcoming = this.checkUpcoming(child.ageInMonths, item.suggestedMonth)

          return {
            ...item,
            suggestedAgeText,
            isOverdue,
            isUpcoming,
            price: item.vaccinePrice,
            vaccineType: item.vaccineType || 1
          }
        })
        .filter(item => {
          // 只显示近期疫苗：逾期的 或 未来3个月内的
          return item.isOverdue || item.isUpcoming
        })
        .sort((a, b) => {
          // 逾期的排在最前面
          if (a.isOverdue && !b.isOverdue) return -1
          if (!a.isOverdue && b.isOverdue) return 1
          // 其他按建议月龄排序
          return (a.suggestedMonth || 0) - (b.suggestedMonth || 0)
        })

      this.setData({ pendingVaccines: pendingItems })
    } catch (error) {
      console.error('加载待接种疫苗失败:', error)
      this.setData({ pendingVaccines: [] })
    }
  },

  formatAge(months) {
    if (!months && months !== 0) return '出生时'
    if (months === 0) return '出生时'
    if (months < 12) return `${months}月龄`
    const years = Math.floor(months / 12)
    const remainMonths = months % 12
    if (remainMonths === 0) return `${years}岁`
    return `${years}岁${remainMonths}月`
  },

  checkOverdue(currentAge, suggestedMonth, maxMonth) {
    if (!suggestedMonth && suggestedMonth !== 0) return false
    if (!maxMonth) return false
    return currentAge > maxMonth
  },

  checkUpcoming(currentAge, suggestedMonth) {
    if (!suggestedMonth && suggestedMonth !== 0) return false
    // 未来3个月内需要接种的疫苗
    const monthsUntilDue = suggestedMonth - currentAge
    return monthsUntilDue >= 0 && monthsUntilDue <= 3
  },

  switchChild() {
    const app = getApp()
    app.globalData.childSelectMode = true
    wx.navigateTo({
      url: '/pages/child/list/list'
    })
  },

  goToAddChild() {
    wx.navigateTo({
      url: '/pages/child/add/add'
    })
  },

  goToPlan() {
    wx.navigateTo({
      url: '/pages/plan/plan'
    })
  },

  handleAppointment(e) {
    const vaccine = e.currentTarget.dataset.vaccine
    const { currentChild } = this.data

    if (!currentChild) {
      wx.showToast({
        title: '请先选择儿童',
        icon: 'none'
      })
      return
    }

    const vaccineId = vaccine.vaccineId || vaccine.id
    const vaccineName = encodeURIComponent(vaccine.vaccineName)
    const vaccineType = vaccine.vaccineType || 1
    const vaccinePrice = vaccine.price || 0
    const doseNumber = vaccine.doseNumber || 1
    const childId = currentChild.id
    const childName = encodeURIComponent(currentChild.childName)

    wx.navigateTo({
      url: `/pages/appointment/clinic/clinic?vaccineId=${vaccineId}&vaccineName=${vaccineName}&vaccineType=${vaccineType}&vaccinePrice=${vaccinePrice}&doseNumber=${doseNumber}&childId=${childId}&childName=${childName}`
    })
  }
})
