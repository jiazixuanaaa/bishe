const { getKnowledgeDetail, getRecommendList } = require('../../../api/knowledge')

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
    articleId: null,
    article: null,
    recommendList: [],
    loading: true
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ articleId: options.id })
      this.loadDetail()
      this.loadRecommend()
    }
  },

  // 加载文章详情
  async loadDetail() {
    try {
      const res = await getKnowledgeDetail(this.data.articleId)
      if (res) {
        const article = {
          ...res,
          categoryText: categoryMap[res.category] || '其他',
          createTimeText: this.formatDate(res.createTime),
          viewCount: res.viewCount || 0
        }

        // 设置页面标题
        wx.setNavigationBarTitle({
          title: article.title.length > 10 ? article.title.substring(0, 10) + '...' : article.title
        })

        this.setData({
          article,
          loading: false
        })
      }
    } catch (error) {
      console.error('加载文章详情失败:', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
      this.setData({ loading: false })
    }
  },

  // 加载推荐文章
  async loadRecommend() {
    try {
      const res = await getRecommendList(5)
      // 过滤掉当前文章，处理viewCount
      const recommendList = (res || [])
        .filter(item => item.id != this.data.articleId)
        .slice(0, 4)
        .map(item => ({
          ...item,
          viewCount: item.viewCount || 0
        }))
      this.setData({ recommendList })
    } catch (error) {
      console.error('加载推荐文章失败:', error)
    }
  },

  // 跳转到其他文章
  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/knowledge/detail/detail?id=${id}`
    })
  },

  // 格式化日期
  formatDate(dateStr) {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }
})
