// pages/plan-templates/index.js
const { getPlanTemplates, getPlanTemplateDetail } = require('../../api/plan')

Page({
  data: {
    templates: [],
    loading: true
  },

  onLoad() {
    this.loadTemplates()
  },

  onPullDownRefresh() {
    this.loadTemplates().finally(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 加载方案模板列表
  async loadTemplates() {
    this.setData({ loading: true })
    try {
      const data = await getPlanTemplates()
      if (data && Array.isArray(data)) {
        this.setData({ templates: data })
      }
    } catch (error) {
      console.error('加载方案模板失败:', error)
      wx.showToast({ title: '加载失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 查看方案详情
  viewTemplateDetail(e) {
    const template = e.currentTarget.dataset.template
    wx.navigateTo({
      url: `/pages/plan-template-detail/index?id=${template.id}&name=${encodeURIComponent(template.templateName)}`
    })
  }
})
