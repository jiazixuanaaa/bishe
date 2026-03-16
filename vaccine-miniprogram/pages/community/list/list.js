// pages/community/list/list.js
const { getPostList } = require('../../../api/community')

Page({
  data: {
    activeCategory: '',
    sortBy: 'latest',
    keyword: '',
    postList: [],
    pageNum: 1,
    pageSize: 10,
    loading: false,
    hasMore: true,  // 是否还有更多数据
    total: 0,       // 总记录数
    needRefresh: false  // 是否需要刷新
  },

  onLoad() {
    this.loadPostList()
  },

  onShow() {
    // 从发帖页返回时刷新列表
    if (this.data.needRefresh) {
      this.refreshList()
      this.setData({ needRefresh: false })
    }
  },

  // 切换分类
  onCategoryChange(e) {
    const category = e.detail.name !== undefined ? e.detail.name : e.detail.title
    this.setData({
      activeCategory: category || '',
      postList: [],
      pageNum: 1,
      hasMore: true
    })
    this.loadPostList()
  },

  // 切换排序
  onSortChange(e) {
    const sortBy = e.currentTarget.dataset.sort
    if (sortBy === this.data.sortBy) return
    this.setData({
      sortBy,
      postList: [],
      pageNum: 1,
      hasMore: true
    })
    this.loadPostList()
  },

  // 搜索
  onSearch(e) {
    this.setData({
      keyword: e.detail,
      postList: [],
      pageNum: 1,
      hasMore: true
    })
    this.loadPostList()
  },

  // 清除搜索
  onSearchClear() {
    this.setData({
      keyword: '',
      postList: [],
      pageNum: 1,
      hasMore: true
    })
    this.loadPostList()
  },

  // 加载帖子列表
  async loadPostList() {
    if (this.data.loading) return
    if (!this.data.hasMore) {
      wx.showToast({ title: '没有更多数据了', icon: 'none', duration: 1500 })
      return
    }

    this.setData({ loading: true })

    try {
      const res = await getPostList({
        pageNum: this.data.pageNum,
        pageSize: this.data.pageSize,
        category: this.data.activeCategory,
        keyword: this.data.keyword,
        sortBy: this.data.sortBy
      })

      const newList = (res.records || []).map(item => ({
        ...item,
        createTime: this.formatTime(item.createTime)
      }))

      const total = res.total
      const currentTotal = this.data.postList.length + newList.length

      this.setData({
        postList: [...this.data.postList, ...newList],
        loading: false,
        hasMore: currentTotal < total,
        total: total
      })
    } catch (error) {
      console.error('加载帖子列表失败:', error)
      this.setData({ loading: false })
    }
  },

  // 刷新列表
  refreshList() {
    this.setData({
      postList: [],
      pageNum: 1,
      hasMore: true  // 重置hasMore状态
    })
    this.loadPostList()
  },

  // 跳转到帖子详情
  goToDetail(e) {
    const postId = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/community/detail/detail?id=${postId}`
    })
  },

  // 跳转到发帖页面
  goToPublish() {
    const userInfo = getApp().globalData.userInfo
    if (!userInfo || !userInfo.id) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      })
      setTimeout(() => {
        wx.navigateTo({
          url: '/pages/login/login'
        })
      }, 1500)
      return
    }

    // 设置刷新标记，发帖后返回时刷新列表
    this.setData({ needRefresh: true })

    wx.navigateTo({
      url: '/pages/community/publish/publish'
    })
  },

  // 格式化时间
  formatTime(timeStr) {
    const time = new Date(timeStr)
    const now = new Date()
    const diff = now - time

    const minute = 60 * 1000
    const hour = 60 * minute
    const day = 24 * hour

    if (diff < minute) {
      return '刚刚'
    } else if (diff < hour) {
      return Math.floor(diff / minute) + '分钟前'
    } else if (diff < day) {
      return Math.floor(diff / hour) + '小时前'
    } else if (diff < 7 * day) {
      return Math.floor(diff / day) + '天前'
    } else {
      return `${time.getMonth() + 1}-${time.getDate()}`
    }
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.refreshList()
    wx.stopPullDownRefresh()
  },

  // 上拉加载更多
  onReachBottom() {
    this.setData({
      pageNum: this.data.pageNum + 1
    })
    this.loadPostList()
  }
})
