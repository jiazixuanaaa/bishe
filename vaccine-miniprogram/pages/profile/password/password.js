// pages/profile/password/password.js
const userApi = require('../../../api/user')

Page({
  data: {
    form: {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    },
    loading: false
  },

  // 字段变化
  onFieldChange(e) {
    const field = e.currentTarget.dataset.field
    this.setData({
      [`form.${field}`]: e.detail
    })
  },

  // 表单验证
  validateForm() {
    const { oldPassword, newPassword, confirmPassword } = this.data.form

    if (!oldPassword) {
      wx.showToast({
        title: '请输入原密码',
        icon: 'none'
      })
      return false
    }

    if (!newPassword) {
      wx.showToast({
        title: '请输入新密码',
        icon: 'none'
      })
      return false
    }

    if (newPassword.length < 6) {
      wx.showToast({
        title: '密码长度至少6位',
        icon: 'none'
      })
      return false
    }

    if (!confirmPassword) {
      wx.showToast({
        title: '请确认新密码',
        icon: 'none'
      })
      return false
    }

    if (newPassword !== confirmPassword) {
      wx.showToast({
        title: '两次密码不一致',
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

      await userApi.changePassword({
        oldPassword: this.data.form.oldPassword,
        newPassword: this.data.form.newPassword
      })

      wx.showToast({
        title: '修改成功',
        icon: 'success'
      })

      setTimeout(() => {
        wx.navigateBack()
      }, 1500)

    } catch (error) {
      console.error('修改密码失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  }
})
