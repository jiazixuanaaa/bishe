// pages/login/login.js
const userApi = require('../../api/user')

Page({
  data: {
    // 切换状态
    isRegister: false,
    // 登录
    phone: '',
    password: '',
    loading: false,
    // 注册
    regPhone: '',
    regPassword: '',
    regConfirmPassword: '',
    regRealName: '',
    regIdCard: '',
    regLoading: false
  },

  onLoad() {
    const app = getApp()
    if (app.checkLogin()) {
      wx.switchTab({ url: '/pages/index/index' })
    }
  },

  // === 登录 ===
  onPhoneInput(e) { this.setData({ phone: e.detail.value }) },
  onPasswordInput(e) { this.setData({ password: e.detail.value }) },

  validateLogin() {
    const { phone, password } = this.data
    if (!phone) { wx.showToast({ title: '请输入手机号', icon: 'none' }); return false }
    if (!/^1[3-9]\d{9}$/.test(phone)) { wx.showToast({ title: '请输入正确的手机号', icon: 'none' }); return false }
    if (!password) { wx.showToast({ title: '请输入密码', icon: 'none' }); return false }
    if (password.length < 6) { wx.showToast({ title: '密码长度不能少于6位', icon: 'none' }); return false }
    return true
  },

  async handleLogin() {
    if (!this.validateLogin()) return
    const { phone, password } = this.data
    try {
      this.setData({ loading: true })
      const res = await userApi.login(phone, password)
      const app = getApp()
      app.setLoginInfo(res.token, res.userInfo)
      wx.showToast({ title: '登录成功', icon: 'success' })
      setTimeout(() => { wx.switchTab({ url: '/pages/index/index' }) }, 1500)
    } catch (error) {
      console.error('登录失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  },

  // === 注册 ===
  onRegPhoneInput(e) { this.setData({ regPhone: e.detail.value }) },
  onRegPasswordInput(e) { this.setData({ regPassword: e.detail.value }) },
  onRegConfirmPasswordInput(e) { this.setData({ regConfirmPassword: e.detail.value }) },
  onRegRealNameInput(e) { this.setData({ regRealName: e.detail.value }) },
  onRegIdCardInput(e) { this.setData({ regIdCard: e.detail.value }) },

  validateRegister() {
    const { regPhone, regPassword, regConfirmPassword, regRealName, regIdCard } = this.data
    if (!regPhone) { wx.showToast({ title: '请输入手机号', icon: 'none' }); return false }
    if (!/^1[3-9]\d{9}$/.test(regPhone)) { wx.showToast({ title: '请输入正确的手机号', icon: 'none' }); return false }
    if (!regPassword) { wx.showToast({ title: '请输入密码', icon: 'none' }); return false }
    if (regPassword.length < 6) { wx.showToast({ title: '密码长度不能少于6位', icon: 'none' }); return false }
    if (!regConfirmPassword) { wx.showToast({ title: '请确认密码', icon: 'none' }); return false }
    if (regPassword !== regConfirmPassword) { wx.showToast({ title: '两次密码输入不一致', icon: 'none' }); return false }
    if (!regRealName) { wx.showToast({ title: '请输入真实姓名', icon: 'none' }); return false }
    if (!regIdCard) { wx.showToast({ title: '请输入身份证号', icon: 'none' }); return false }
    if (!/^[1-9]\d{5}(18|19|20|21|22|23)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/.test(regIdCard)) {
      wx.showToast({ title: '请输入正确的身份证号', icon: 'none' }); return false
    }
    return true
  },

  async handleRegister() {
    if (!this.validateRegister()) return
    const { regPhone, regPassword, regConfirmPassword, regRealName, regIdCard } = this.data
    try {
      this.setData({ regLoading: true })
      await userApi.register({
        phone: regPhone,
        password: regPassword,
        confirmPassword: regConfirmPassword,
        nickname: regRealName,
        idCard: regIdCard
      })
      wx.showToast({ title: '注册成功', icon: 'success' })
      setTimeout(() => { this.switchToLogin() }, 1500)
    } catch (error) {
      console.error('注册失败:', error)
    } finally {
      this.setData({ regLoading: false })
    }
  },

  // === 切换 ===
  switchToRegister() {
    this.setData({ isRegister: true })
  },
  switchToLogin() {
    this.setData({ isRegister: false })
  }
})
