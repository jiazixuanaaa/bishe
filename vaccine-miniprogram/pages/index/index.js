const { getParentAppointments } = require('../../api/appointment')
const { getChildList } = require('../../api/child')
const { getChildActivePlan } = require('../../api/plan')
const { getUnreadCount } = require('../../api/message')
const { getRecommendList } = require('../../api/knowledge')
const { getPostList } = require('../../api/community')

Page({
  data: {
    currentChild: null,
    pendingVaccines: [],
    recentAppointments: [],
    unreadCount: 0,
    progressTotal: 0,
    progressDone: 0,
    progressPercent: 0,
    knowledgeList: [],
    hotPosts: []
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    this.loadData()
    this.loadUnreadCount()
    this.loadExtraData()
  },

  // 加载数据
  async loadData() {
    const app = getApp()

    // 检查登录状态
    if (!app.checkLogin()) {
      wx.reLaunch({
        url: '/pages/login/login'
      })
      return
    }

    // 获取当前儿童
    let currentChild = app.getCurrentChild()

    // 如果没有当前儿童，尝试自动加载儿童列表并设置第一个
    if (!currentChild) {
      try {
        const userInfo = app.globalData.userInfo
        if (userInfo && userInfo.id) {
          const children = await getChildList(userInfo.id)
          if (children && children.length > 0) {
            currentChild = children[0]
            app.setCurrentChild(currentChild)
          }
        }
      } catch (error) {
        console.error('自动加载儿童列表失败:', error)
      }
    }

    this.setData({ currentChild })

    // 如果有当前儿童，加载相关数据
    if (this.data.currentChild) {
      this.loadPendingVaccines()
      this.loadRecentAppointments()
      this.loadProgress()
    }
  },

  // 加载未读消息数
  async loadUnreadCount() {
    const app = getApp()
    if (!app.globalData.token) return
    try {
      const res = await getUnreadCount()
      const count = res.count || 0
      app.globalData.unreadCount = count
      this.setData({ unreadCount: count })
    } catch (e) { console.warn('获取未读消息失败:', e) }
  },

  // 加载知识推荐和社区热帖
  async loadExtraData() {
    const app = getApp()
    if (!app.globalData.token) return
    try {
      const [knowledge, posts] = await Promise.all([
        getRecommendList(3).catch(() => []),
        getPostList({ pageNum: 1, pageSize: 3, sortBy: 'hot' }).catch(() => ({ records: [] }))
      ])
      this.setData({
        knowledgeList: knowledge || [],
        hotPosts: (posts && posts.records) || (Array.isArray(posts) ? posts.slice(0, 3) : [])
      })
    } catch (e) { console.error('加载推荐数据失败:', e) }
  },

  // 加载接种进度
  async loadProgress() {
    try {
      const planData = await getChildActivePlan(this.data.currentChild.id)
      if (planData && planData.items) {
        const total = planData.items.length
        const done = planData.items.filter(i => i.status === 1).length
        this.setData({
          progressTotal: total,
          progressDone: done,
          progressPercent: total > 0 ? Math.round(done / total * 100) : 0
        })
      }
    } catch (e) { console.error('加载接种进度失败:', e) }
  },

  // 加载待接种疫苗
  async loadPendingVaccines() {
    try {
      const childId = this.data.currentChild.id
      const planData = await getChildActivePlan(childId)

      if (planData && planData.items && planData.items.length > 0) {
        // 筛选待接种的疫苗项（status === 0）
        const pendingItems = planData.items.filter(item => item.status === 0)
        const today = new Date()
        today.setHours(0, 0, 0, 0)

        const formattedPlans = pendingItems.map(item => {
          const suggestedDate = item.suggestedDate
          let daysLeft = null

          if (suggestedDate) {
            const targetDate = new Date(suggestedDate)
            targetDate.setHours(0, 0, 0, 0)
            daysLeft = Math.floor((targetDate - today) / (1000 * 60 * 60 * 24))
          }

          return {
            ...item,
            suggestedDate: suggestedDate,
            daysLeft: daysLeft
          }
        })

        // 按建议接种日期排序，最近的排前面
        formattedPlans.sort((a, b) => (a.daysLeft || 999) - (b.daysLeft || 999))

        this.setData({
          pendingVaccines: formattedPlans.slice(0, 5)
        })
      } else {
        this.setData({
          pendingVaccines: []
        })
      }
    } catch (error) {
      console.error('加载待接种疫苗失败:', error)
      this.setData({
        pendingVaccines: []
      })
    }
  },

  // 加载近期预约
  async loadRecentAppointments() {
    try {
      const app = getApp()
      const userInfo = app.globalData.userInfo
      if (!userInfo || !userInfo.id) {
        return
      }

      // 获取待完成的预约（status=1 表示待接种）
      const res = await getParentAppointments(userInfo.id, 1)
      const appointments = res || []

      // 格式化日期显示，只显示最近3条
      const formattedAppointments = appointments.slice(0, 3).map(item => {
        const date = new Date(item.appointmentDate)
        return {
          ...item,
          day: date.getDate(),
          month: `${date.getMonth() + 1}月`
        }
      })

      this.setData({
        recentAppointments: formattedAppointments
      })
    } catch (error) {
      console.error('加载近期预约失败:', error)
      this.setData({
        recentAppointments: []
      })
    }
  },

  // 切换儿童
  switchChild() {
    // 设置全局标识，表示是选择模式
    const app = getApp()
    app.globalData.childSelectMode = true

    wx.navigateTo({
      url: '/pages/child/list/list'
    })
  },

  // 添加儿童
  goToAddChild() {
    wx.navigateTo({
      url: '/pages/child/add/add'
    })
  },

  // 快捷预约
  handleQuickAppointment(e) {
    const vaccine = e.currentTarget.dataset.vaccine
    wx.navigateTo({
      url: `/pages/appointment/clinic/clinic?vaccineId=${vaccine.vaccineId}&vaccineName=${vaccine.vaccineName}&doseNumber=${vaccine.doseNumber || 1}`
    })
  },

  // 跳转到疫苗预约
  goToAppointment() {
    if (!this.data.currentChild) {
      wx.showToast({
        title: '请先添加儿童档案',
        icon: 'none'
      })
      return
    }
    wx.navigateTo({
      url: '/pages/appointment/list/list'
    })
  },

  // 跳转到接种计划（完整计划）
  goToPlan() {
    if (!this.data.currentChild) {
      wx.showToast({
        title: '请先添加儿童档案',
        icon: 'none'
      })
      return
    }
    // 跳转到完整接种计划页面
    wx.navigateTo({
      url: '/pages/plan/plan'
    })
  },

  // 跳转到近期待接种页面
  goToUpcoming() {
    if (!this.data.currentChild) {
      wx.showToast({
        title: '请先添加儿童档案',
        icon: 'none'
      })
      return
    }
    // 跳转到近期待接种页面
    wx.navigateTo({
      url: '/pages/upcoming/upcoming'
    })
  },

  // 跳转到接种记录
  goToRecord() {
    if (!this.data.currentChild) {
      wx.showToast({
        title: '请先添加儿童档案',
        icon: 'none'
      })
      return
    }
    wx.navigateTo({
      url: '/pages/record/record'
    })
  },

  // 跳转到儿童档案列表
  goToChildList() {
    wx.navigateTo({
      url: '/pages/child/list/list'
    })
  },

  // 跳转到预约列表
  goToAppointmentList() {
    wx.navigateTo({
      url: '/pages/appointment/list/list'
    })
  },

  // 跳转到购买方案（方案模板列表）
  goToPurchasedPlan() {
    wx.navigateTo({
      url: '/pages/plan-templates/index'
    })
  },

  // 跳转到已购买方案列表
  goToMyPlans() {
    wx.navigateTo({
      url: '/pages/my-plans/index'
    })
  },

  // 跳转到消息页
  goToMessage() {
    wx.navigateTo({ url: '/pages/message/message' })
  },

  // 跳转到知识详情
  goToKnowledgeDetail(e) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({ url: `/pages/knowledge/detail/detail?id=${id}` })
  },

  // 跳转到帖子详情
  goToPostDetail(e) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({ url: `/pages/community/detail/detail?id=${id}` })
  },

  // 跳转到疫苗知识库
  goToKnowledge() {
    wx.navigateTo({
      url: '/pages/knowledge/list/list'
    })
  }
})