// 儿童档案相关API
const { get, post, put, del } = require('../utils/request')

// 添加儿童档案
const addChild = (data) => {
  return post('/child/add', data)
}

// 更新儿童档案
const updateChild = (childId, data) => {
  return put(`/child/${childId}`, data)
}

// 删除儿童档案
const deleteChild = (childId) => {
  return del(`/child/${childId}`)
}

// 获取儿童档案详情
const getChildDetail = (childId) => {
  return get(`/child/${childId}`)
}

// 查询家长名下的儿童列表
const getChildList = (parentId) => {
  return get(`/child/list/${parentId}`)
}

module.exports = {
  addChild,
  updateChild,
  deleteChild,
  getChildDetail,
  getChildList
}



