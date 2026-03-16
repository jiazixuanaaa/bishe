import request from '@/utils/request'

/**
 * 添加儿童档案
 */
export function addChild(data) {
  return request({
    url: '/api/child/add',
    method: 'post',
    data
  })
}

/**
 * 更新儿童档案
 */
export function updateChild(id, data) {
  return request({
    url: `/api/child/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除儿童档案
 */
export function deleteChild(id) {
  return request({
    url: `/api/child/${id}`,
    method: 'delete'
  })
}

/**
 * 获取儿童档案详情
 */
export function getChildDetail(id) {
  return request({
    url: `/api/child/${id}`,
    method: 'get'
  })
}

/**
 * 查询家长名下的儿童列表
 */
export function getChildrenByParent(parentId) {
  return request({
    url: `/api/child/list/${parentId}`,
    method: 'get'
  })
}

/**
 * 分页查询儿童档案
 */
export function getChildPage(data) {
  return request({
    url: '/api/child/page',
    method: 'post',
    data
  })
}