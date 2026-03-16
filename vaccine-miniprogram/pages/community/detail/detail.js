// pages/community/detail/detail.js
const { getPostDetail, togglePostLike, getCommentList, createComment, toggleCommentLike } = require('../../../api/community')

Page({
  data: {
    postId: null,
    post: {},
    commentList: [],
    commentText: '',
    replyTo: null
  },

  onLoad(options) {
    this.setData({ postId: options.id })
    this.loadPostDetail()
    this.loadComments()
  },

  async loadPostDetail(incrementView = true) {
    try {
      const data = await getPostDetail(this.data.postId, incrementView)
      this.setData({ post: data })
    } catch (error) {
      console.error('加载帖子详情失败:', error)
      wx.showToast({ title: '加载失败', icon: 'none' })
    }
  },

  async loadComments() {
    try {
      const data = await getCommentList(this.data.postId)
      this.setData({ commentList: data || [] })
    } catch (error) {
      console.error('加载评论失败:', error)
    }
  },

  async toggleLike() {
    const app = getApp()
    const userInfo = app.globalData.userInfo
    if (!userInfo || !userInfo.id) {
      this.showLoginTip()
      return
    }

    try {
      await togglePostLike(this.data.postId)
      const post = this.data.post
      const isLiked = !post.isLiked
      this.setData({
        'post.isLiked': isLiked,
        'post.likeCount': isLiked ? post.likeCount + 1 : post.likeCount - 1
      })
    } catch (error) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  },

  async toggleCommentLike(e) {
    const app = getApp()
    const userInfo = app.globalData.userInfo
    if (!userInfo || !userInfo.id) {
      this.showLoginTip()
      return
    }

    const commentId = e.currentTarget.dataset.id
    try {
      await toggleCommentLike(commentId)
      this.loadComments()
    } catch (error) {
      console.error('点赞评论失败:', error)
    }
  },

  replyComment(e) {
    this.setData({
      replyTo: {
        commentId: e.currentTarget.dataset.id,
        userName: e.currentTarget.dataset.user
      }
    })
  },

  onCommentInput(e) {
    this.setData({ commentText: e.detail.value })
  },

  async sendComment() {
    const app = getApp()
    const userInfo = app.globalData.userInfo
    if (!userInfo || !userInfo.id) {
      this.showLoginTip()
      return
    }

    if (!this.data.commentText.trim()) {
      wx.showToast({ title: '请输入评论内容', icon: 'none' })
      return
    }

    try {
      await createComment({
        postId: this.data.postId,
        content: this.data.commentText,
        parentId: this.data.replyTo ? this.data.replyTo.commentId : null,
        replyToUserName: this.data.replyTo ? this.data.replyTo.userName : null
      })
      wx.showToast({ title: '评论成功', icon: 'success' })
      this.setData({ commentText: '', replyTo: null })
      this.loadComments()
      this.loadPostDetail(false)
    } catch (error) {
      wx.showToast({ title: '评论失败', icon: 'none' })
    }
  },

  previewImage(e) {
    wx.previewImage({
      current: e.currentTarget.dataset.url,
      urls: this.data.post.imageList
    })
  },

  showLoginTip() {
    wx.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => {
      wx.navigateTo({ url: '/pages/login/login' })
    }, 1500)
  }
})
