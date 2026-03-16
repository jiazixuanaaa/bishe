const { get, post } = require('../utils/request')

// 获取用户消息列表
const getMessageList = () => {
  return get('/message/list')
}

// 获取未读消息数量
const getUnreadCount = (silent = false) => {
  return get('/message/unread-count', {}, { silent })
}

// 标记单条消息为已读
const markAsRead = (id) => {
  return post(`/message/read/${id}`)
}

// 标记所有消息为已读
const markAllAsRead = () => {
  return post('/message/read-all')
}

module.exports = {
  getMessageList,
  getUnreadCount,
  markAsRead,
  markAllAsRead
}
