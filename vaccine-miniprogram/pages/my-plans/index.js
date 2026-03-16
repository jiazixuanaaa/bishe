// pages/my-plans/index.js
const { getChildrenPurchasedPlans } = require('../../api/plan')

Page({
  data: {
    plans: [],
    loading: true
  },

  onLoad() {
    this.loadPlans()
  },

  onShow() {
    this.loadPlans()
  },

  onPullDownRefresh() {
    this.loadPlans().finally(() => {
      wx.stopPullDownRefresh()
    })
  },

  async loadPlans() {
    this.setData({ loading: true })
    try {
      const app = getApp()
      const userInfo = app.globalData.userInfo
      if (!userInfo || !userInfo.id) {
        wx.showToast({ title: '请先登录', icon: 'none' })
        return
      }

      // 获取已购买方案（新格式：包含儿童信息）
      const data = await getChildrenPurchasedPlans(userInfo.id)
      const allPlans = []

      // 遍历每个儿童的数据
      if (data && Array.isArray(data)) {
        for (const childData of data) {
          const child = childData.child
          const plans = childData.plans || []

          // 遍历该儿童的所有方案
          for (const plan of plans) {
            allPlans.push({
              ...plan,
              childName: child ? child.childName : '未知儿童',
              statusText: this.getStatusText(plan.status),
              statusType: this.getStatusType(plan.status),
              createTimeText: this.formatDate(plan.createTime),
              priceText: plan.totalPrice ? '¥' + Number(plan.totalPrice).toFixed(2) : '¥0.00'
            })
          }
        }
      }

      this.setData({ plans: allPlans })
    } catch (error) {
      console.error('加载已购买方案失败:', error)
      wx.showToast({ title: '加载失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  getStatusText(status) {
    const statusMap = {
      0: '待确认',
      1: '已生效',
      2: '已取消',
      3: '已完成'
    }
    return statusMap[status] || '未知'
  },

  getStatusType(status) {
    const typeMap = {
      0: 'warning',
      1: 'success',
      2: 'default',
      3: 'primary'
    }
    return typeMap[status] || 'default'
  },

  formatDate(dateStr) {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
  },

  // 查看方案详情
  viewPlanDetail(e) {
    const plan = e.currentTarget.dataset.plan
    wx.navigateTo({
      url: `/pages/my-plan-detail/index?planId=${plan.id}&planName=${encodeURIComponent(plan.planName)}`
    })
  },

  // 去购买方案
  goToBuyPlan() {
    wx.navigateTo({
      url: '/pages/plan-templates/index'
    })
  }
})
