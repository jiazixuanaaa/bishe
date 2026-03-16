// pages/register/register.js
const userApi = require('../../api/user')

Page({
  data: {
    phone: '',
    password: '',
    confirmPassword: '',
    realName: '',
    idCard: '',
    loading: false
  },

  // 手机号输入
  onPhoneChange(e) {
    this.setData({
      phone: e.detail
    })
  },

  // 密码输入
  onPasswordChange(e) {
    this.setData({
      password: e.detail
    })
  },

  // 确认密码输入
  onConfirmPasswordChange(e) {
    this.setData({
      confirmPassword: e.detail
    })
  },

  // 真实姓名输入
  onRealNameChange(e) {
    this.setData({
      realName: e.detail
    })
  },

  // 身份证号输入
  onIdCardChange(e) {
    this.setData({
      idCard: e.detail
    })
  },

  // 表单验证
  validateForm() {
    const { phone, password, confirmPassword, realName, idCard } = this.data

    if (!phone) {
      wx.showToast({
        title: '请输入手机号',
        icon: 'none'
      })
      return false
    }

    if (!/^1[3-9]\d{9}$/.test(phone)) {
      wx.showToast({
        title: '请输入正确的手机号',
        icon: 'none'
      })
      return false
    }

    if (!password) {
      wx.showToast({
        title: '请输入密码',
        icon: 'none'
      })
      return false
    }

    if (password.length < 6) {
      wx.showToast({
        title: '密码长度不能少于6位',
        icon: 'none'
      })
      return false
    }

    if (!confirmPassword) {
      wx.showToast({
        title: '请确认密码',
        icon: 'none'
      })
      return false
    }

    if (password !== confirmPassword) {
      wx.showToast({
        title: '两次密码输入不一致',
        icon: 'none'
      })
      return false
    }

    if (!realName) {
      wx.showToast({
        title: '请输入真实姓名',
        icon: 'none'
      })
      return false
    }

    if (!idCard) {
      wx.showToast({
        title: '请输入身份证号',
        icon: 'none'
      })
      return false
    }

    if (!/^[1-9]\d{5}(18|19|20|21|22|23)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/.test(idCard)) {
      wx.showToast({
        title: '请输入正确的身份证号',
        icon: 'none'
      })
      return false
    }

    return true
  },

  // 注册处理
  async handleRegister() {
    // 表单验证
    if (!this.validateForm()) {
      return
    }

    const { phone, password, confirmPassword, realName, idCard } = this.data

    try {
      this.setData({ loading: true })

      // 调用注册接口
      await userApi.register({
        phone,
        password,
        confirmPassword,
        nickname: realName,
        idCard: idCard
      })

      wx.showToast({
        title: '注册成功',
        icon: 'success'
      })

      // 延迟跳转到登录页
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)

    } catch (error) {
      console.error('注册失败:', error)
      // Toast已在request.js中处理
    } finally {
      this.setData({ loading: false })
    }
  },

  // 返回登录
  goToLogin() {
    wx.navigateBack()
  }
})