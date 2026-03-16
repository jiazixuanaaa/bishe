// 接种记录相关API
const { get, post } = require('../utils/request')

// 获取儿童的接种记录
const getChildRecords = (childId) => {
  return get(`/record/child/${childId}`)
}

// 获取儿童的接种记录（按方案分组）
const getChildRecordsGrouped = (childId) => {
  return get(`/record/child/${childId}/grouped`)
}

// 获取家长所有儿童的接种记录
const getParentChildrenRecords = (parentId) => {
  return get(`/record/parent/${parentId}`)
}

// 获取接种记录详情
const getRecordDetail = (recordId) => {
  return get(`/record/${recordId}`)
}

// 添加接种记录（医护端）
const addRecord = (data) => {
  return post('/record/add', data)
}

module.exports = {
  getChildRecords,
  getChildRecordsGrouped,
  getParentChildrenRecords,
  getRecordDetail,
  addRecord
}



