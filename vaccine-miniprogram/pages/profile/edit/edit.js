// pages/profile/edit/edit.js
const userApi = require('../../../api/user')

Page({
  data: {
    form: {
      nickname: '',
      realName: '',
      idCard: '',
      gender: null
    },
    showGender: false,
    genderText: '',
    genderColumns: [
      { text: '女', value: 0 },
      { text: '男', value: 1 }
    ],
    loading: false
  },

  onLoad() {
    this.loadUserInfo()
  },

  // 加载用户信息
  loadUserInfo() {
    const app = getApp()
    const userInfo = app.globalData.userInfo

    if (!userInfo) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      })
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
      return
    }

    this.setData({
      form: {
        nickname: userInfo.nickname || '',
        realName: userInfo.realName || '',
        idCard: userInfo.idCard || '',
        gender: userInfo.gender
      },
      genderText: userInfo.gender === 1 ? '男' : userInfo.gender === 0 ? '女' : ''
    })
  },

  // 字段变化
  onFieldChange(e) {
    const field = e.currentTarget.dataset.field
    this.setData({
      [`form.${field}`]: e.detail
    })
  },

  // 显示性别选择器
  showGenderPicker() {
    this.setData({ showGender: true })
  },

  // 关闭性别选择器
  closeGenderPicker() {
    this.setData({ showGender: false })
  },

  // 性别确认
  onGenderConfirm(e) {
    const { value, index } = e.detail
    const genderValue = typeof value === 'object' ? value.value : value
    this.setData({
      'form.gender': genderValue,
      genderText: this.data.genderColumns[index].text,
      showGender: false
    })
  },

  // 表单验证
  validateForm() {
    const { nickname, realName, idCard } = this.data.form

    if (!nickname) {
      wx.showToast({
        title: '请输入昵称',
        icon: 'none'
      })
      return false
    }

    if (idCard && !/^[1-9]\d{5}(18|19|20|21|22|23)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/.test(idCard)) {
      wx.showToast({
        title: '请输入正确的身份证号',
        icon: 'none'
      })
      return false
    }

    return true
  },

  // 提交表单
  async handleSubmit() {
    if (!this.validateForm()) {
      return
    }

    try {
      this.setData({ loading: true })

      const app = getApp()
      const userId = app.globalData.userInfo.id

      await userApi.updateUserInfo({
        id: userId,
        ...this.data.form
      })

      // 更新全局用户信息
      const updatedUserInfo = {
        ...app.globalData.userInfo,
        ...this.data.form
      }
      app.globalData.userInfo = updatedUserInfo
      wx.setStorageSync('userInfo', updatedUserInfo)

      wx.showToast({
        title: '保存成功',
        icon: 'success'
      })

      setTimeout(() => {
        wx.navigateBack()
      }, 1500)

    } catch (error) {
      console.error('保存失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  }
})
