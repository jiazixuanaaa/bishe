// pages/plan-template-detail/index.js
const { getPlanTemplateDetail } = require('../../api/plan')

Page({
  data: {
    templateId: null,
    template: null,
    loading: true
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ templateId: options.id })
      this.loadTemplateDetail(options.id)
    }
    if (options.name) {
      wx.setNavigationBarTitle({
        title: decodeURIComponent(options.name)
      })
    }
  },

  // 加载方案详情
  async loadTemplateDetail(templateId) {
    this.setData({ loading: true })
    try {
      const data = await getPlanTemplateDetail(templateId)
      if (data) {
        this.setData({ template: data })
      }
    } catch (error) {
      console.error('加载方案详情失败:', error)
      wx.showToast({ title: '加载失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 选择此方案，跳转到购买页面
  goToPurchase() {
    const template = this.data.template
    if (!template) return

    // 跳转到购买方案页面
    wx.navigateTo({
      url: `/pages/purchased-plan/index?templateCode=${template.templateCode}`
    })
  }
})
