// 请求封装

// 请求拦截器
const request = (options) => {
  return new Promise((resolve, reject) => {
    const app = getApp()
    const { url, method = 'GET', data = {}, header = {}, showError = true, silent = false } = options

    // 添加token
    const token = app ? app.globalData.token : wx.getStorageSync('token')
    if (token) {
      header.Authorization = `Bearer ${token}`
    }

    // 获取 baseUrl
    const baseUrl = app ? app.globalData.baseUrl : 'http://172.19.225.184:8080/api'

    wx.request({
      url: `${baseUrl}${url}`,
      method,
      data,
      header: {
        'content-type': 'application/json',
        ...header
      },
      success: (res) => {
        const { code, data, message } = res.data

        // 请求成功
        if (code === 200) {
          resolve(data)
        } else if (code === 1007 || code === 1008 || code === 1009) {
          // token失效或过期
          if (!silent) {
            // 先清token，避免重复弹窗
            if (app) {
              app.globalData.token = null
              app.globalData.userInfo = null
              wx.removeStorageSync('token')
              wx.removeStorageSync('userInfo')
            }
            wx.showModal({
              title: '提示',
              content: '登录已过期，请重新登录',
              showCancel: false,
              confirmText: '去登录',
              success: () => {
                wx.reLaunch({ url: '/pages/login/login' })
              }
            })
          }
          reject(new Error(message || '登录已过期'))
        } else {
          console.warn('业务错误:', message || '操作失败')
          reject(new Error(message || '操作失败'))
        }
      },
      fail: (err) => {
        if (!silent) {
          wx.showToast({ title: '网络请求失败', icon: 'none' })
        }
        reject(err)
      }
    })
  })
}

// GET请求
const get = (url, data = {}, options = {}) => {
  return request({ url, method: 'GET', data, ...options })
}

// POST请求
const post = (url, data = {}, options = {}) => {
  return request({ url, method: 'POST', data, ...options })
}

// PUT请求
const put = (url, data = {}) => {
  return request({ url, method: 'PUT', data })
}

// DELETE请求
const del = (url, data = {}) => {
  return request({ url, method: 'DELETE', data })
}

module.exports = {
  request,
  get,
  post,
  put,
  del
}



