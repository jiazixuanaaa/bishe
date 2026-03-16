import request from '@/utils/request'

/**
 * 分页查询消息通知
 */
export function getMessagePage(params) {
  return request({
    url: '/admin/message/page',
    method: 'get',
    params
  })
}

/**
 * 发送消息（单个用户）
 */
export function sendMessage(data) {
  return request({
    url: '/admin/message/send',
    method: 'post',
    data
  })
}

/**
 * 批量发送消息
 */
export function sendBatchMessage(data) {
  return request({
    url: '/admin/message/send-batch',
    method: 'post',
    data
  })
}

/**
 * 删除消息
 */
export function deleteMessage(id) {
  return request({
    url: `/admin/message/${id}`,
    method: 'delete'
  })
}

/**
 * 获取消息统计
 */
export function getMessageStats() {
  return request({
    url: '/admin/message/stats',
    method: 'get'
  })
}
