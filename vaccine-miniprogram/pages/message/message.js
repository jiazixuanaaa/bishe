// pages/message/message.js
const messageApi = require('../../api/message')
const app = getApp()

Page({
  data: {
    messageList: [],
    loading: false
  },

  onLoad() {
    this.loadMessageList()
  },

  onShow() {
    this.loadMessageList()
    // 刷新未读消息角标
    app.updateUnreadCount()
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadMessageList().then(() => {
      wx.stopPullDownRefresh()
      app.updateUnreadCount()
    })
  },

  // 加载消息列表
  async loadMessageList() {
    this.setData({ loading: true })
    try {
      const messages = await messageApi.getMessageList()

      // 格式化消息数据
      const formattedMessages = (messages || []).map(item => ({
        id: item.id,
        title: item.title,
        content: item.content,
        type: this.getMessageType(item.messageType),
        isRead: item.readStatus === 1,
        createTime: this.formatTime(item.createTime || item.sendTime),
        relatedId: item.relatedId,
        relatedType: item.relatedType
      }))

      this.setData({
        messageList: formattedMessages,
        loading: false
      })
    } catch (error) {
      console.error('加载消息列表失败:', error)
      this.setData({
        messageList: [],
        loading: false
      })
    }
  },

  // 根据消息类型返回类型标识
  getMessageType(messageType) {
    // 1-接种提醒, 2-预约通知, 3-系统通知
    switch (messageType) {
      case 1:
        return 'appointment'
      case 2:
        return 'record'
      case 3:
        return 'plan'
      default:
        return 'appointment'
    }
  },

  // 格式化时间
  formatTime(timeStr) {
    if (!timeStr) return ''
    // 处理后端返回的时间格式
    if (timeStr.includes('T')) {
      return timeStr.replace('T', ' ').substring(0, 16)
    }
    return timeStr.substring(0, 16)
  },

  // 标记已读
  async markAsRead(e) {
    const id = e.currentTarget.dataset.id
    const item = this.data.messageList.find(m => m.id === id)

    if (item && item.isRead) {
      // 已读消息点击可跳转到相关页面
      this.navigateToRelated(item)
      return
    }

    try {
      await messageApi.markAsRead(id)

      // 更新本地状态
      const messageList = this.data.messageList.map(item => {
        if (item.id === id) {
          return { ...item, isRead: true }
        }
        return item
      })
      this.setData({ messageList })

      // 更新未读消息角标
      app.updateUnreadCount()

      // 跳转到相关页面
      this.navigateToRelated(item)
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  },

  // 跳转到相关页面
  navigateToRelated(item) {
    if (!item || !item.relatedId) return
    switch (item.relatedType) {
      case 'appointment':
        wx.navigateTo({ url: '/pages/appointment/list/list' })
        break
      case 'vaccination':
      case 'record':
        wx.navigateTo({ url: '/pages/record/record' })
        break
      case 'plan':
        wx.navigateTo({ url: '/pages/plan/plan' })
        break
      case 'child':
        wx.navigateTo({ url: '/pages/child/list/list' })
        break
      default:
        break
    }
  },

  // 全部标记为已读
  async markAllAsRead() {
    const hasUnread = this.data.messageList.some(item => !item.isRead)
    if (!hasUnread) {
      wx.showToast({
        title: '没有未读消息',
        icon: 'none'
      })
      return
    }

    try {
      await messageApi.markAllAsRead()

      // 更新本地状态
      const messageList = this.data.messageList.map(item => ({
        ...item,
        isRead: true
      }))
      this.setData({ messageList })

      // 更新未读消息角标
      app.updateUnreadCount()

      wx.showToast({
        title: '已全部标为已读',
        icon: 'success'
      })
    } catch (error) {
      console.error('全部标记已读失败:', error)
    }
  }
})
