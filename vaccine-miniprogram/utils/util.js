// 工具函数

// 格式化日期
const formatDate = (date, format = 'YYYY-MM-DD') => {
  if (!date) return ''
  
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  const second = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hour)
    .replace('mm', minute)
    .replace('ss', second)
}

// 计算年龄（月）
const calculateAgeInMonths = (birthDate) => {
  if (!birthDate) return 0
  
  const birth = new Date(birthDate)
  const now = new Date()
  
  const years = now.getFullYear() - birth.getFullYear()
  const months = now.getMonth() - birth.getMonth()
  
  return years * 12 + months
}

// 计算年龄（文本描述）
const calculateAge = (birthDate) => {
  if (!birthDate) return ''
  
  const months = calculateAgeInMonths(birthDate)
  
  if (months < 12) {
    return `${months}个月`
  } else {
    const years = Math.floor(months / 12)
    const remainMonths = months % 12
    if (remainMonths === 0) {
      return `${years}岁`
    } else {
      return `${years}岁${remainMonths}个月`
    }
  }
}

// 性别转换
const getGenderText = (gender) => {
  return gender === 1 ? '男' : '女'
}

// 疫苗类型转换
const getVaccineTypeText = (type) => {
  return type === 1 ? '一类疫苗（免费）' : '二类疫苗（自费）'
}

// 预约状态转换
const getAppointmentStatusText = (status) => {
  const statusMap = {
    1: '待接种',
    2: '已完成',
    3: '已取消',
    4: '已改期',
    5: '已过期'
  }
  return statusMap[status] || '未知状态'
}

// 接种记录状态转换
const getRecordStatusText = (status) => {
  const statusMap = {
    1: '正常',
    2: '补种',
    3: '加强'
  }
  return statusMap[status] || '未知'
}

// 手机号验证
const validatePhone = (phone) => {
  return /^1[3-9]\d{9}$/.test(phone)
}

// 身份证号验证
const validateIdCard = (idCard) => {
  return /^[1-9]\d{5}(18|19|20)\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$/.test(idCard)
}

// 防抖函数
const debounce = (fn, delay = 500) => {
  let timer = null
  return function(...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}

// 节流函数
const throttle = (fn, delay = 500) => {
  let lastTime = 0
  return function(...args) {
    const now = Date.now()
    if (now - lastTime >= delay) {
      fn.apply(this, args)
      lastTime = now
    }
  }
}

module.exports = {
  formatDate,
  calculateAgeInMonths,
  calculateAge,
  getGenderText,
  getVaccineTypeText,
  getAppointmentStatusText,
  getRecordStatusText,
  validatePhone,
  validateIdCard,
  debounce,
  throttle
}



