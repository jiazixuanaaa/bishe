// 预约状态映射
export const APPOINTMENT_STATUS = {
  1: { text: '待接种', type: 'warning' },
  2: { text: '已完成', type: 'success' },
  3: { text: '已取消', type: 'info' },
  4: { text: '已改期', type: 'primary' },
  5: { text: '已过期', type: 'danger' }
}

// 接种记录状态映射
export const RECORD_STATUS = {
  1: { text: '已接种', type: 'success' },
  2: { text: '未接种', type: 'warning' },
  3: { text: '延迟接种', type: 'danger' }
}

// 身份证脱敏
export function maskIdCard(idCard) {
  if (!idCard || idCard.length < 8) return idCard || ''
  return idCard.substring(0, 4) + '****' + idCard.substring(idCard.length - 4)
}

// 获取状态类型
export function getStatusType(statusMap, status) {
  return statusMap[status]?.type || 'info'
}

// 获取状态文本
export function getStatusText(statusMap, status) {
  return statusMap[status]?.text || '未知'
}
