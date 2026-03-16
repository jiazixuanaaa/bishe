// pages/profile/profile.js
Page({
  data: {
    userInfo: {}
  },

  onShow() {
    this.loadUserInfo()
  },

  // 加载用户信息
  loadUserInfo() {
    const app = getApp()
    const userInfo = app.globalData.userInfo

    if (!userInfo) {
      wx.reLaunch({
        url: '/pages/login/login'
      })
      return
    }

    this.setData({
      userInfo
    })
  },

  // 跳转到儿童列表
  goToChildList() {
    wx.navigateTo({
      url: '/pages/child/list/list'
    })
  },

  // 跳转到预约记录
  goToAppointmentRecord() {
    wx.navigateTo({
      url: '/pages/appointment-record/index'
    })
  },

  // 跳转到方案商城
  goToPlanTemplates() {
    wx.navigateTo({
      url: '/pages/plan-templates/index'
    })
  },

  // 跳转到我的方案
  goToMyPlans() {
    wx.navigateTo({
      url: '/pages/my-plans/index'
    })
  },

  // 跳转到消息通知
  goToMessage() {
    wx.navigateTo({
      url: '/pages/message/message'
    })
  },

  // 跳转到编辑个人信息
  goToEditProfile() {
    wx.navigateTo({
      url: '/pages/profile/edit/edit'
    })
  },

  // 跳转到修改密码
  goToChangePassword() {
    wx.navigateTo({
      url: '/pages/profile/password/password'
    })
  },

  // 跳转到关于我们
  goToAbout() {
    wx.showModal({
      title: '关于我们',
      content: '婴幼儿疫苗接种管理系统\n版本：1.0.0\n\n参考小豆苗APP优化设计',
      showCancel: false
    })
  },

  // 退出登录
  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          const app = getApp()
          app.logout()
        }
      }
    })
  }
})
