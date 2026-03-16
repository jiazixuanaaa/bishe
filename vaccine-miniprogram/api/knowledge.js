// 疫苗知识库API
const { get } = require('../utils/request')

// 获取知识库列表
const getKnowledgeList = (category) => {
  const url = category ? `/knowledge/list?category=${category}` : '/knowledge/list'
  return get(url)
}

// 获取知识详情
const getKnowledgeDetail = (id) => {
  return get(`/knowledge/${id}`)
}

// 获取推荐文章
const getRecommendList = (limit = 5) => {
  return get(`/knowledge/recommend?limit=${limit}`)
}

module.exports = {
  getKnowledgeList,
  getKnowledgeDetail,
  getRecommendList
}
