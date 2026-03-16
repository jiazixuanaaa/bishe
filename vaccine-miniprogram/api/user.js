// 用户相关API
const { get, post, put } = require('../utils/request')

// 用户注册
const register = (data) => {
  return post('/parent/register', data)
}

// 用户登录
const login = (phone, password) => {
  return post(`/parent/login?phone=${phone}&password=${encodeURIComponent(password)}`)
}

// 微信登录
const wxLogin = (code) => {
  return post(`/parent/wx-login?code=${code}`)
}

// 获取用户信息
const getUserInfo = (userId) => {
  return get(`/parent/info/${userId}`)
}

// 更新用户信息
const updateUserInfo = (data) => {
  return put('/parent/info', data)
}

// 修改密码
const changePassword = (data) => {
  const app = getApp()
  const userId = app.globalData.userInfo.id
  return put(`/parent/password?userId=${userId}&oldPassword=${encodeURIComponent(data.oldPassword)}&newPassword=${encodeURIComponent(data.newPassword)}`)
}

module.exports = {
  register,
  login,
  wxLogin,
  getUserInfo,
  updateUserInfo,
  changePassword
}



