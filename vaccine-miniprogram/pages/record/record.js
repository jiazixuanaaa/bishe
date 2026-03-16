// pages/record/record.js
const recordApi = require('../../api/record')
const { calculateAge } = require('../../utils/util')

Page({
  data: {
    loading: true,
    currentChild: null,
    planGroups: [], // 按方案分组的接种记录
    outsideRecords: [], // 方案外的接种记录
    filterType: 'all' // 筛选类型：all-全部, planId-特定方案, outside-方案外
  },

  onShow() {
    this.loadData()
  },

  async loadData() {
    this.setData({ loading: true })

    const app = getApp()
    const currentChild = app.getCurrentChild()

    if (!currentChild) {
      this.setData({
        currentChild: null,
        planGroups: [],
        outsideRecords: [],
        loading: false
      })
      return
    }

    this.setData({
      currentChild: {
        ...currentChild,
        ageText: calculateAge(currentChild.birthDate) // 添加格式化的年龄文本
      }
    })
    await this.loadRecordList(currentChild)
    this.setData({ loading: false })
  },

  async loadRecordList(child) {
    try {
      const data = await recordApi.getChildRecordsGrouped(child.id)

      // 处理方案分组数据
      const planGroups = (data.plans || []).map(plan => ({
        ...plan,
        expanded: true, // 默认展开
        records: (plan.records || []).map(record => ({
          ...record,
          doseText: `第${record.doseNumber}剂${record.totalDoses ? `（共${record.totalDoses}剂）` : ''}`,
          priceText: record.price !== null && record.price !== undefined
            ? (record.price > 0 ? `￥${record.price}` : '免费')
            : ''
        }))
      }))

      // 处理方案外记录
      const outsideRecords = (data.outsideRecords || []).map(record => ({
        ...record,
        doseText: `第${record.doseNumber}剂${record.totalDoses ? `（共${record.totalDoses}剂）` : ''}`,
        priceText: record.price !== null && record.price !== undefined
          ? (record.price > 0 ? `￥${record.price}` : '免费')
          : ''
      }))

      this.setData({
        planGroups,
        outsideRecords
      })
    } catch (error) {
      console.error('加载接种记录失败:', error)
      this.setData({
        planGroups: [],
        outsideRecords: []
      })
    }
  },

  // 切换方案展开/折叠
  togglePlanExpand(e) {
    const index = e.currentTarget.dataset.index
    const expanded = this.data.planGroups[index].expanded

    this.setData({
      [`planGroups[${index}].expanded`]: !expanded
    })
  },

  switchChild() {
    const app = getApp()
    app.globalData.childSelectMode = true
    wx.navigateTo({
      url: '/pages/child/list/list'
    })
  }
})
