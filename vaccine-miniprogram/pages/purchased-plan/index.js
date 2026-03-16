// pages/purchased-plan/index.js
const { getChildList } = require('../../api/child')
const {
  previewPurchasedPlan,
  createPurchasedPlan,
  payPurchasedPlan,
  getChildActivePlan,
  getPlanTemplateByCode,
  applyTemplateToChild,
  payTemplatePlan
} = require('../../api/plan')
const { calculateAge } = require('../../utils/util')

Page({
  data: {
    children: [],
    selectedChild: null,
    templateCode: null, // 选择的方案模板编码
    templateInfo: null, // 方案模板信息
    previewPlan: null,
    planDetail: null,
    submitting: false,
    loading: true
  },

  onLoad(options) {
    // 保存方案模板编码
    if (options.templateCode) {
      this.setData({ templateCode: options.templateCode })
      this.loadTemplateInfo(options.templateCode)
    }

    // 如果传入了childId，直接选择该儿童
    if (options.childId) {
      this.loadChildAndSelect(options.childId)
    } else {
      this.loadChildren()
    }
  },

  onShow() {
    // 如果已选择儿童，刷新数据
    if (this.data.selectedChild) {
      this.refreshPlanData()
    }
  },

  // 加载方案模板信息
  async loadTemplateInfo(templateCode) {
    try {
      const data = await getPlanTemplateByCode(templateCode)
      if (data) {
        this.setData({ templateInfo: data })
      }
    } catch (error) {
      console.error('加载方案模板失败:', error)
    }
  },

  // 加载儿童列表
  async loadChildren() {
    this.setData({ loading: true })
    try {
      const app = getApp()
      const userInfo = app.globalData.userInfo
      if (!userInfo || !userInfo.id) {
        wx.showToast({ title: '请先登录', icon: 'none' })
        return
      }

      const data = await getChildList(userInfo.id)
      if (data && Array.isArray(data)) {
        // 计算每个儿童的月龄和格式化年龄文本
        const children = data.map(child => {
          let ageInMonths = 0
          if (child.birthDate) {
            const birthDate = new Date(child.birthDate)
            const now = new Date()
            ageInMonths = (now.getFullYear() - birthDate.getFullYear()) * 12 +
                          (now.getMonth() - birthDate.getMonth())
          }
          return {
            ...child,
            ageInMonths,
            ageText: calculateAge(child.birthDate)
          }
        })
        this.setData({ children })

        // 如果只有一个儿童，自动选择
        if (children.length === 1) {
          this.selectChild({ currentTarget: { dataset: { child: children[0] } } })
        }
      }
    } catch (error) {
      console.error('加载儿童列表失败:', error)
      wx.showToast({ title: '加载失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 加载指定儿童并选择
  async loadChildAndSelect(childId) {
    this.setData({ loading: true })
    try {
      const app = getApp()
      const userInfo = app.globalData.userInfo
      if (!userInfo || !userInfo.id) {
        wx.showToast({ title: '请先登录', icon: 'none' })
        return
      }

      const data = await getChildList(userInfo.id)
      if (data && Array.isArray(data)) {
        const children = data.map(child => {
          let ageInMonths = 0
          if (child.birthDate) {
            const birthDate = new Date(child.birthDate)
            const now = new Date()
            ageInMonths = (now.getFullYear() - birthDate.getFullYear()) * 12 +
                          (now.getMonth() - birthDate.getMonth())
          }
          return {
            ...child,
            ageInMonths,
            ageText: calculateAge(child.birthDate)
          }
        })
        this.setData({ children })

        // 找到指定的儿童并选择
        const targetChild = children.find(c => c.id == childId)
        if (targetChild) {
          this.selectChild({ currentTarget: { dataset: { child: targetChild } } })
        }
      }
    } catch (error) {
      console.error('加载儿童失败:', error)
      wx.showToast({ title: '加载失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 选择儿童
  async selectChild(e) {
    const child = e.currentTarget.dataset.child
    this.setData({
      selectedChild: child,
      previewPlan: null,
      planDetail: null
    })

    // 如果有选择的方案模板，显示该模板信息
    if (this.data.templateInfo) {
      this.setData({
        previewPlan: {
          ...this.data.templateInfo,
          totalVaccines: this.data.templateInfo.items ? this.data.templateInfo.items.length : 0
        }
      })
    }
  },

  // 切换儿童
  changeChild() {
    this.setData({
      selectedChild: null,
      previewPlan: this.data.templateInfo ? {
        ...this.data.templateInfo,
        totalVaccines: this.data.templateInfo.items ? this.data.templateInfo.items.length : 0
      } : null,
      planDetail: null
    })
  },

  // 刷新方案数据
  async refreshPlanData() {
    // 当前显示的是模板信息，不需要刷新
  },

  // 格式化方案数据
  formatPlanData(data) {
    const formatPrice = (price) => {
      if (price === null || price === undefined) return '0.00'
      return Number(price).toFixed(2)
    }

    const formatDate = (dateStr) => {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
    }

    const items = (data.items || []).map(item => ({
      ...item,
      vaccinePrice: formatPrice(item.vaccinePrice),
      suggestedDate: formatDate(item.suggestedDate),
      vaccinatedDate: formatDate(item.vaccinatedDate)
    }))

    return {
      ...data,
      basePrice: formatPrice(data.basePrice),
      vaccinePrice: formatPrice(data.vaccinePrice),
      totalPrice: formatPrice(data.totalPrice),
      items
    }
  },

  // 确认选择此方案
  handlePurchase() {
    if (!this.data.selectedChild || !this.data.templateInfo) return

    const { templateName, priceText } = this.data.templateInfo
    const childName = this.data.selectedChild.childName

    wx.showModal({
      title: '确认选择方案',
      content: `您将为 ${childName} 选择「${templateName}」\n参考费用: ${priceText}\n\n提示：本平台仅提供信息管理和预约服务，疫苗接种费用请到门诊现场支付。`,
      confirmText: '确认选择',
      cancelText: '取消',
      success: (res) => {
        if (res.confirm) {
          this.applyPlanToChild()
        }
      }
    })
  },

  // 将方案应用到儿童
  async applyPlanToChild() {
    this.setData({ submitting: true })
    wx.showLoading({ title: '正在生成计划...' })

    try {
      const { selectedChild, templateCode, templateInfo } = this.data
      if (!selectedChild || !templateCode) {
        throw new Error('参数不完整')
      }

      // 1. 调用后端API生成接种计划
      const plan = await applyTemplateToChild(selectedChild.id, templateCode)
      wx.hideLoading()

      if (!plan || !plan.id) {
        throw new Error('生成计划失败')
      }

      // 2. 确认生成计划
      wx.showModal({
        title: '确认生成计划',
        content: `方案：${templateInfo.templateName}\n参考费用：${templateInfo.priceText}\n\n点击确认将生成接种计划`,
        confirmText: '确认',
        cancelText: '取消',
        success: async (res) => {
          if (res.confirm) {
            await this.confirmPlan(plan.id)
          } else {
            wx.showToast({ title: '已取消', icon: 'none' })
            this.setData({ submitting: false })
          }
        }
      })
    } catch (error) {
      const errorMsg = (error && error.message) ? error.message : '操作失败'

      // 先关闭所有可能存在的弹窗和loading
      wx.hideLoading()
      wx.hideToast()

      this.setData({ submitting: false })

      // 延迟后显示弹窗
      setTimeout(() => {
        wx.showModal({
          title: '提示',
          content: errorMsg,
          showCancel: true,
          confirmText: '去查看',
          cancelText: '知道了',
          success: (res) => {
            if (res.confirm) {
              wx.navigateTo({ url: '/pages/my-plans/index' })
            }
          }
        })
      }, 300)
    }
  },

  // 确认计划
  async confirmPlan(planId) {
    wx.showLoading({ title: '处理中...' })

    try {
      // 模拟处理延迟
      await new Promise(resolve => setTimeout(resolve, 1000))

      // 调用确认接口
      const result = await payTemplatePlan(planId)
      wx.hideLoading()

      if (result) {
        wx.showToast({ title: '计划已生成', icon: 'success' })
        setTimeout(() => {
          // 返回上一页或跳转到接种计划页
          wx.navigateBack()
        }, 1500)
      } else {
        wx.showToast({ title: '操作失败', icon: 'none' })
      }
    } catch (error) {
      console.error('操作失败:', error)
      wx.hideLoading()
      wx.showToast({ title: error.message || '操作失败', icon: 'none' })
    } finally {
      this.setData({ submitting: false })
    }
  }
})
