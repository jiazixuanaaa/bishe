// pages/community/publish/publish.js
const { createPost } = require('../../../api/community')

Page({
  data: {
    title: '',
    content: '',
    category: '',
    categoryText: '',
    imageList: [],
    categories: ['疫苗咨询', '育儿经验', '健康知识', '其他'],
    showCategoryPicker: false,
    submitting: false
  },

  // 标题输入
  onTitleChange(e) {
    this.setData({
      title: e.detail
    })
  },

  // 内容输入
  onContentChange(e) {
    this.setData({
      content: e.detail
    })
  },

  // 显示分类选择器
  showCategoryPicker() {
    this.setData({
      showCategoryPicker: true
    })
  },

  // 关闭分类选择器
  closeCategoryPicker() {
    this.setData({
      showCategoryPicker: false
    })
  },

  // 确认选择分类
  onCategoryConfirm(e) {
    const category = e.detail.value
    this.setData({
      category: category,
      categoryText: category,
      showCategoryPicker: false
    })
  },

  // 选择图片
  chooseImage() {
    const maxCount = 3 - this.data.imageList.length

    wx.chooseImage({
      count: maxCount,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePaths = res.tempFilePaths
        this.setData({
          imageList: [...this.data.imageList, ...tempFilePaths]
        })
      }
    })
  },

  // 删除图片
  deleteImage(e) {
    const index = e.currentTarget.dataset.index
    const newList = this.data.imageList.filter((_, i) => i !== index)
    this.setData({
      imageList: newList
    })
  },

  // 提交帖子
  submitPost() {
    const userInfo = getApp().globalData.userInfo
    if (!userInfo || !userInfo.id) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      setTimeout(() => {
        wx.navigateTo({ url: '/pages/login/login' })
      }, 1500)
      return
    }

    if (!this.data.title.trim()) {
      wx.showToast({ title: '请输入标题', icon: 'none' })
      return
    }
    if (!this.data.content.trim()) {
      wx.showToast({ title: '请输入内容', icon: 'none' })
      return
    }
    if (!this.data.category) {
      wx.showToast({ title: '请选择分类', icon: 'none' })
      return
    }

    this.setData({ submitting: true })

    // 图片上传暂用本地路径
    const images = this.data.imageList.join(',')
    this.publishPost(images)
  },

  async publishPost(images) {
    try {
      await createPost({
        title: this.data.title,
        content: this.data.content,
        category: this.data.category,
        images: images
      })
      wx.showToast({ title: '发布成功', icon: 'success' })
      setTimeout(() => { wx.navigateBack() }, 1500)
    } catch (error) {
      wx.showToast({ title: '发布失败', icon: 'none' })
      this.setData({ submitting: false })
    }
  }
})
