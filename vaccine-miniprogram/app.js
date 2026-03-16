// app.js
const messageApi = require('./api/message')

App({
  onLaunch() {
    // 检查登录状态
    this.checkLogin()
  },

  globalData: {
    userInfo: null,
    token: null,
    baseUrl: 'http://192.168.245.1:8080/api', // 后端API地址
    currentChild: null, // 当前选中的儿童
    childSelectMode: false, // 是否为儿童选择模式
    unreadCount: 0 // 未读消息数
  },

  // 检查登录状态
  checkLogin() {
    try {
      const token = wx.getStorageSync('token')
      const userInfo = wx.getStorageSync('userInfo')

      if (token && userInfo) {
        this.globalData.token = token
        this.globalData.userInfo = userInfo
        // 登录状态有效，更新未读消息数量
        this.updateUnreadCount()
        return true
      }
      return false
    } catch (error) {
      console.error('checkLogin - 错误:', error)
      return false
    }
  },

  // 设置登录信息
  setLoginInfo(token, userInfo) {
    this.globalData.token = token
    this.globalData.userInfo = userInfo

    try {
      wx.setStorageSync('token', token)
      wx.setStorageSync('userInfo', userInfo)

      // 登录成功后更新未读消息数量
      this.updateUnreadCount()
    } catch (error) {
      console.error('setLoginInfo - 保存失败:', error)
    }
  },

  // 退出登录
  logout() {
    this.globalData.token = null
    this.globalData.userInfo = null
    this.globalData.currentChild = null
    this.globalData.unreadCount = 0
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
    wx.removeStorageSync('currentChild')

    // 跳转到登录页
    wx.reLaunch({
      url: '/pages/login/login'
    })
  },

  // 设置当前儿童
  setCurrentChild(child) {
    this.globalData.currentChild = child
    wx.setStorageSync('currentChild', child)
  },

  // 获取当前儿童
  getCurrentChild() {
    if (!this.globalData.currentChild) {
      this.globalData.currentChild = wx.getStorageSync('currentChild')
    }
    return this.globalData.currentChild
  },

  // 更新未读消息数量
  updateUnreadCount() {
    if (!this.globalData.token || !this.globalData.userInfo) {
      return
    }

    messageApi.getUnreadCount(true).then(res => {
      this.globalData.unreadCount = res.count || 0
    }).catch(err => {
      console.warn('获取未读消息数量失败（非关键功能）:', err.message || err)
    })
  }
})



