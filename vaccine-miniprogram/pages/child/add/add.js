// pages/child/add/add.js
const childApi = require('../../../api/child')

Page({
  data: {
    form: {
      childName: '',
      idCard: '',
      gender: null,
      birthDate: '',
      birthPlace: '',
      currentAddress: '',
      contactPhone: '',
      remark: ''
    },
    isEdit: false,
    childId: null,
    loading: false,
    showGender: false,
    showDate: false,
    genderText: '',
    genderColumns: [
      { text: '男', value: 1 },
      { text: '女', value: 0 }
    ],
    currentDate: new Date().getTime(),
    minDate: new Date(2000, 0, 1).getTime(),
    maxDate: new Date().getTime()
  },

  onLoad(options) {
    if (options.id) {
      this.setData({
        isEdit: true,
        childId: options.id
      })
      this.loadChildDetail(options.id)
    }
  },

  // 加载儿童详情
  async loadChildDetail(id) {
    try {
      const child = await childApi.getChildDetail(id)

      // 字段映射：后端字段名 -> 前端表单字段名
      this.setData({
        form: {
          childName: child.childName,
          idCard: child.idCard,
          gender: child.gender,
          birthDate: child.birthDate,
          birthPlace: child.birthPlace || '',
          currentAddress: child.address || '',  // 后端是 address
          contactPhone: child.guardianPhone || '',  // 后端是 guardianPhone
          remark: child.remark || ''
        },
        genderText: child.gender === 1 ? '男' : '女'
      })
    } catch (error) {
      console.error('加载儿童详情失败:', error)
    }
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
    // value 可能是对象，需要提取实际的数值
    const genderValue = typeof value === 'object' ? value.value : value
    this.setData({
      'form.gender': genderValue,
      genderText: this.data.genderColumns[index].text,
      showGender: false
    })
  },

  // 显示日期选择器
  showDatePicker() {
    this.setData({ showDate: true })
  },

  // 关闭日期选择器
  closeDatePicker() {
    this.setData({ showDate: false })
  },

  // 日期确认
  onDateConfirm(e) {
    const date = new Date(e.detail)
    const birthDate = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
    this.setData({
      'form.birthDate': birthDate,
      showDate: false
    })
  },

  // 表单验证
  validateForm() {
    const { childName, idCard, gender, birthDate } = this.data.form

    if (!childName) {
      wx.showToast({
        title: '请输入儿童姓名',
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

    if (gender === null) {
      wx.showToast({
        title: '请选择性别',
        icon: 'none'
      })
      return false
    }

    if (!birthDate) {
      wx.showToast({
        title: '请选择出生日期',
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
      const userInfo = app.globalData.userInfo

      // 准备提交数据，字段名与后端DTO匹配
      const data = {
        childName: this.data.form.childName,
        gender: this.data.form.gender,
        birthDate: this.data.form.birthDate,
        idCard: this.data.form.idCard,
        address: this.data.form.currentAddress || '',
        guardianPhone: this.data.form.contactPhone || '',
        // 以下字段前端表单中没有，但后端DTO支持，如果以后需要可以添加
        // birthCertificate: this.data.form.birthCertificate || '',
        // guardianName: this.data.form.guardianName || '',
        // guardianRelation: this.data.form.guardianRelation || '',
        // bloodType: this.data.form.bloodType || '',
        // allergyHistory: this.data.form.allergyHistory || '',
        // medicalHistory: this.data.form.medicalHistory || ''
      }

      if (this.data.isEdit) {
        const result = await childApi.updateChild(this.data.childId, data)

        // 如果编辑的是当前选中的儿童，需要更新全局状态
        const app = getApp()
        const currentChild = app.getCurrentChild()
        if (currentChild && currentChild.id == this.data.childId) {
          // 重新获取儿童详情并更新
          const updatedChild = await childApi.getChildDetail(this.data.childId)
          app.setCurrentChild(updatedChild)
        }

        wx.showToast({
          title: '保存成功',
          icon: 'success'
        })
      } else {
        const childId = await childApi.addChild(data)

        // 添加成功后，获取完整的儿童信息
        if (childId) {
          try {
            const newChild = await childApi.getChildDetail(childId)

            // 设置为当前儿童
            app.setCurrentChild(newChild)
          } catch (error) {
            console.error('获取儿童详情失败:', error)
          }
        }

        wx.showToast({
          title: '添加成功',
          icon: 'success'
        })
      }

      setTimeout(() => {
        wx.navigateBack()
      }, 1500)

    } catch (error) {
      console.error('提交失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  }
})