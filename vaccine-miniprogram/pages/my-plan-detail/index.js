// pages/my-plan-detail/index.js
const { getPlanDetailWithItems } = require('../../api/plan')

Page({
  data: {
    planId: null,
    plan: null,
    items: [],
    loading: true
  },

  onLoad(options) {
    if (options.planId) {
      this.setData({ planId: options.planId })
      this.loadPlanDetail(options.planId)
    }
    if (options.planName) {
      wx.setNavigationBarTitle({
        title: decodeURIComponent(options.planName)
      })
    }
  },

  async loadPlanDetail(planId) {
    this.setData({ loading: true })
    try {
      const data = await getPlanDetailWithItems(planId)
      if (data) {
        const plan = data.plan
        const items = data.items || []

        // 格式化方案数据
        const formattedPlan = {
          ...plan,
          statusText: this.getStatusText(plan.status),
          statusType: this.getStatusType(plan.status),
          priceText: plan.totalPrice ? '¥' + Number(plan.totalPrice).toFixed(2) : '¥0.00',
          createTimeText: this.formatDate(plan.createTime),
          payTimeText: plan.payTime ? this.formatDate(plan.payTime) : '-'
        }

        // 格式化疫苗列表
        const formattedItems = items.map(item => ({
          ...item,
          statusText: this.getItemStatusText(item.status),
          statusType: this.getItemStatusType(item.status),
          priceText: item.vaccinePrice ? '¥' + Number(item.vaccinePrice).toFixed(2) : '免费',
          suggestedDateText: this.formatDate(item.suggestedDate),
          vaccinatedDateText: item.vaccinatedDate ? this.formatDate(item.vaccinatedDate) : '-',
          vaccineTypeText: item.vaccineType === 1 ? '一类(免费)' : '二类(自费)'
        }))

        this.setData({
          plan: formattedPlan,
          items: formattedItems
        })
      }
    } catch (error) {
      console.error('加载方案详情失败:', error)
      wx.showToast({ title: '加载失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  getStatusText(status) {
    const statusMap = {
      0: '待支付',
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

  getItemStatusText(status) {
    const statusMap = {
      0: '待接种',
      1: '已接种',
      2: '已跳过'
    }
    return statusMap[status] || '未知'
  },

  getItemStatusType(status) {
    const typeMap = {
      0: 'warning',
      1: 'success',
      2: 'default'
    }
    return typeMap[status] || 'default'
  },

  formatDate(dateStr) {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
  },

  // 点击疫苗跳转预约
  onVaccineClick(e) {
    const item = e.currentTarget.dataset.item
    const plan = this.data.plan

    // 只有待接种的疫苗才能预约
    if (item.status !== 0) {
      if (item.status === 1) {
        wx.showToast({ title: '该疫苗已接种', icon: 'none' })
      } else if (item.status === 2) {
        wx.showToast({ title: '该疫苗已跳过', icon: 'none' })
      }
      return
    }

    // 跳转到预约页面，传递疫苗信息和儿童ID
    wx.navigateTo({
      url: `/pages/appointment/clinic/clinic?vaccineId=${item.vaccineId}&vaccineName=${encodeURIComponent(item.vaccineName)}&doseNumber=${item.doseNumber}&childId=${plan.childId}`
    })
  }
})
