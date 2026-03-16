import request from '@/utils/request'

/**
 * 分页查询接种计划规则
 */
export function getPlanRulePage(params) {
  return request({
    url: '/api/plan-rule/page',
    method: 'get',
    params
  })
}

/**
 * 根据疫苗ID获取计划规则
 */
export function getPlanRulesByVaccine(vaccineId) {
  return request({
    url: `/api/plan-rule/vaccine/${vaccineId}`,
    method: 'get'
  })
}

/**
 * 获取计划规则详情
 */
export function getPlanRuleDetail(id) {
  return request({
    url: `/api/plan-rule/${id}`,
    method: 'get'
  })
}

/**
 * 新增计划规则
 */
export function addPlanRule(data) {
  return request({
    url: '/api/plan-rule',
    method: 'post',
    data
  })
}

/**
 * 修改计划规则
 */
export function updatePlanRule(data) {
  return request({
    url: '/api/plan-rule',
    method: 'put',
    data
  })
}

/**
 * 删除计划规则
 */
export function deletePlanRule(id) {
  return request({
    url: `/api/plan-rule/${id}`,
    method: 'delete'
  })
}

/**
 * 修改计划规则状态
 */
export function updatePlanRuleStatus(id, status) {
  return request({
    url: `/api/plan-rule/${id}/status`,
    method: 'put',
    params: { status }
  })
}
