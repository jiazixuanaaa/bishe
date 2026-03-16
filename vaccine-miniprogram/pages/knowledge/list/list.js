const { getKnowledgeList } = require('../../../api/knowledge')

// 分类映射
const categoryMap = {
  1: '疫苗科普',
  2: '接种须知',
  3: '常见问题',
  4: '不良反应',
  5: '育儿知识'
}

Page({
  data: {
    currentCategory: 0,
    articles: [],
    loading: true
  },

  onLoad() {
    this.loadArticles()
  },

  onPullDownRefresh() {
    this.loadArticles().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 切换分类
  switchCategory(e) {
    const category = parseInt(e.currentTarget.dataset.category)
    if (category === this.data.currentCategory) return

    this.setData({ currentCategory: category })
    this.loadArticles()
  },

  // 加载文章列表
  async loadArticles() {
    this.setData({ loading: true })

    try {
      const category = this.data.currentCategory || null
      const res = await getKnowledgeList(category)
      const articles = (res || []).map(item => ({
        ...item,
        categoryText: categoryMap[item.category] || '其他',
        viewCount: item.viewCount || 0
      }))

      this.setData({
        articles,
        loading: false
      })
    } catch (error) {
      console.error('加载文章失败:', error)
      this.setData({
        articles: [],
        loading: false
      })
    }
  },

  // 跳转到详情页
  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/knowledge/detail/detail?id=${id}`
    })
  }
})
