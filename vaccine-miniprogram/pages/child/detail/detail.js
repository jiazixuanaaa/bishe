// pages/child/detail/detail.js
const childApi = require('../../../api/child')

Page({
  data: {
    detail: {},
    childId: null
  },

  onLoad(options) {
    if (options.id) {
      this.setData({
        childId: options.id
      })
      this.loadDetail()
    }
  },

  // 加载详情
  async loadDetail() {
    try {
      const detail = await childApi.getChildDetail(this.data.childId)
      this.setData({
        detail
      })
    } catch (error) {
      console.error('加载详情失败:', error)
    }
  },

  // 跳转到编辑
  goToEdit() {
    wx.navigateTo({
      url: `/pages/child/add/add?id=${this.data.childId}`
    })
  }
})
