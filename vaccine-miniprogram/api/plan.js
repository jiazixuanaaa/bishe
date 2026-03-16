// 接种计划相关API
const { get, post } = require('../utils/request')

// ========== 购买方案相关 API ==========

// 预览方案（获取价格和疫苗列表）
const previewPurchasedPlan = (childId, includeType2 = true) => {
  return get('/plan/preview', { childId, includeType2 })
}

// 创建方案
const createPurchasedPlan = (childId, includeType2 = true) => {
  return post(`/plan/create?childId=${childId}&includeType2=${includeType2}`)
}

// 支付方案
const payPurchasedPlan = (planId) => {
  return post(`/plan/pay/${planId}`)
}

// 取消方案
const cancelPurchasedPlan = (planId) => {
  return post(`/plan/cancel/${planId}`)
}

// 获取方案详情
const getPurchasedPlanDetail = (planId) => {
  return get(`/plan/detail/${planId}`)
}

// 获取我的方案列表
const getMyPurchasedPlans = () => {
  return get('/plan/my-plans')
}

// 获取儿童的有效方案
const getChildActivePlan = (childId) => {
  return get(`/plan/child-active/${childId}`)
}

// ========== 方案模板相关 API ==========

// 获取所有方案模板列表
const getPlanTemplates = () => {
  return get('/plan-template/list')
}

// 获取方案模板详情
const getPlanTemplateDetail = (templateId) => {
  return get(`/plan-template/detail/${templateId}`)
}

// 根据编码获取方案模板
const getPlanTemplateByCode = (templateCode) => {
  return get(`/plan-template/code/${templateCode}`)
}

// 将方案模板应用到儿童
const applyTemplateToChild = (childId, templateCode) => {
  return post(`/plan-template/apply?childId=${childId}&templateCode=${templateCode}`)
}

// 模拟支付接种计划
const payTemplatePlan = (planId) => {
  return post(`/plan-template/pay/${planId}`)
}

// 获取家长所有儿童的已购买方案
const getChildrenPurchasedPlans = (parentId) => {
  return get(`/plan-template/purchased/${parentId}`)
}

// 获取方案详情及疫苗列表
const getPlanDetailWithItems = (planId) => {
  return get(`/plan-template/plan-detail/${planId}`)
}

module.exports = {
  // 购买方案相关
  previewPurchasedPlan,
  createPurchasedPlan,
  payPurchasedPlan,
  cancelPurchasedPlan,
  getPurchasedPlanDetail,
  getMyPurchasedPlans,
  getChildActivePlan,
  // 方案模板相关
  getPlanTemplates,
  getPlanTemplateDetail,
  getPlanTemplateByCode,
  applyTemplateToChild,
  payTemplatePlan,
  getChildrenPurchasedPlans,
  getPlanDetailWithItems
}

