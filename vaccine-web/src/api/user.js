import request from '@/utils/request'

/**
 * 分页查询家长用户列表
 */
export function getParentUserPage(params) {
  return request({
    url: '/api/parent/page',
    method: 'get',
    params
  })
}

/**
 * 修改用户状态
 */
export function updateParentUserStatus(id, status) {
  return request({
    url: `/api/parent/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 获取用户详情
 */
export function getParentUserDetail(id) {
  return request({
    url: `/api/parent/info/${id}`,
    method: 'get'
  })
}

/**
 * 分页查询用户（通用）
 */
export function getUserPage(params) {
  return request({
    url: '/api/parent/page',
    method: 'get',
    params
  })
}
