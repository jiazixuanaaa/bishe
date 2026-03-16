// pages/child/list/list.js
const childApi = require('../../../api/child')

Page({
  data: {
    childList: [],
    currentChild: null,
    selectMode: false
  },

  onLoad(options) {
    if (options.select === 'true') {
      this.setData({ selectMode: true })
    }
  },

  onShow() {
    const app = getApp()

    // 检查全局选择模式标识
    if (app.globalData.childSelectMode) {
      this.setData({ selectMode: true })
    }

    // 获取最新的当前儿童
    const currentChild = app.getCurrentChild()

    this.setData({
      currentChild: currentChild
    })

    // 重新加载列表
    this.loadChildList()
  },

  // 加载儿童列表
  async loadChildList() {
    try {
      const app = getApp()
      const userInfo = app.globalData.userInfo

      if (!userInfo) {
        return
      }

      const list = await childApi.getChildList(userInfo.id)

      this.setData({
        childList: list
      })
    } catch (error) {
      console.error('加载儿童列表失败:', error)
    }
  },

  // 选择儿童
  selectChild(e) {
    const child = e.currentTarget.dataset.child
    const app = getApp()
    app.setCurrentChild(child)

    this.setData({
      currentChild: child
    })

    wx.showToast({
      title: '已选择',
      icon: 'success'
    })

    if (this.data.selectMode) {
      // 清除选择模式标识
      app.globalData.childSelectMode = false
      this.setData({ selectMode: false })

      setTimeout(() => {
        wx.navigateBack()
      }, 1000)
    }
  },

  // 跳转到详情
  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/child/detail/detail?id=${id}`
    })
  },

  // 跳转到编辑
  goToEdit(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/child/add/add?id=${id}`
    })
  },

  // 跳转到添加
  goToAdd() {
    wx.navigateTo({
      url: '/pages/child/add/add'
    })
  }
})