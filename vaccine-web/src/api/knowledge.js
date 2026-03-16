import request from '@/utils/request'

/**
 * 分页查询疫苗知识
 */
export function getKnowledgePage(params) {
  return request({
    url: '/admin/knowledge/page',
    method: 'get',
    params
  })
}

/**
 * 新增疫苗知识
 */
export function addKnowledge(data) {
  return request({
    url: '/admin/knowledge',
    method: 'post',
    data
  })
}

/**
 * 更新疫苗知识
 */
export function updateKnowledge(id, data) {
  return request({
    url: `/admin/knowledge/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除疫苗知识
 */
export function deleteKnowledge(id) {
  return request({
    url: `/admin/knowledge/${id}`,
    method: 'delete'
  })
}

/**
 * 发布/下架疫苗知识
 */
export function publishKnowledge(id, status) {
  return request({
    url: `/admin/knowledge/${id}/publish`,
    method: 'put',
    params: { status }
  })
}

/**
 * 获取疫苗知识详情
 */
export function getKnowledgeDetail(id) {
  return request({
    url: `/admin/knowledge/${id}`,
    method: 'get'
  })
}
