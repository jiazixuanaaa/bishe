import request from '@/utils/request'

/**
 * 登记接种记录
 */
export function addVaccinationRecord(data) {
  return request({
    url: '/api/record/add',
    method: 'post',
    data
  })
}

/**
 * 获取儿童的接种记录
 */
export function getChildRecords(childId) {
  return request({
    url: `/api/record/child/${childId}`,
    method: 'get'
  })
}

/**
 * 获取接种记录详情
 */
export function getRecordDetail(id) {
  return request({
    url: `/api/record/${id}`,
    method: 'get'
  })
}

/**
 * 分页查询接种记录
 */
export function getRecordPage(data) {
  return request({
    url: '/api/record/page',
    method: 'post',
    data
  })
}

/**
 * 获取下一针接种提醒列表
 * @param {Object} params - 查询参数
 * @param {number} params.clinicId - 门诊ID（可选）
 * @param {string} params.status - 状态筛选：all/upcoming/today/overdue
 */
export function getNextDoseReminders(params) {
  return request({
    url: '/api/record/next-dose-reminders',
    method: 'get',
    params
  })
}

/**
 * 修复旧数据的下一针日期
 */
export function fixNextDoseDates() {
  return request({
    url: '/api/record/fix-next-dose-dates',
    method: 'post'
  })
}

/**
 * 发送接种提醒
 * @param {Object} data - 提醒参数
 * @param {number} data.parentId - 家长ID
 * @param {string} data.childName - 儿童姓名
 * @param {string} data.vaccineName - 疫苗名称
 * @param {string} data.nextDoseDate - 应接种日期
 * @param {string} data.reminderType - 提醒类型：timely(及时接种) 或 overdue(逾期)
 * @param {number} data.nextDose - 下一针次
 * @param {number} data.totalDose - 总针次
 */
export function sendReminder(data) {
  return request({
    url: '/api/record/send-reminder',
    method: 'post',
    data
  })
}

/**
 * 删除/忽略接种提醒
 * @param {Object} data - 参数
 * @param {string} data.reminderType - 提醒类型：next_dose 或 appointment
 * @param {number} data.recordId - 接种记录ID（next_dose类型时使用）
 * @param {number} data.appointmentId - 预约记录ID（appointment类型时使用）
 */
export function dismissReminder(data) {
  return request({
    url: '/api/record/dismiss-reminder',
    method: 'post',
    data
  })
}

/**
 * 删除接种记录
 */
export function deleteRecord(id) {
  return request({
    url: `/api/record/${id}`,
    method: 'delete'
  })
}

