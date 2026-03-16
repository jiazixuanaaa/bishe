// pages/plan/plan.js
const planApi = require('../../api/plan')
const inventoryApi = require('../../api/inventory')
const { calculateAge } = require('../../utils/util')

Page({
  data: {
    loading: true,
    childrenPlans: [], // 所有儿童的已购方案 [{ child: {}, plan: {}, items: [], outsideRecords: [], expanded: false }]
    noPlanChildren: [], // 没有购买方案的儿童
    showVaccineDetail: false, // 是否显示疫苗详情弹窗
    selectedVaccine: null, // 当前选中的疫苗
    selectedChild: null, // 当前选中疫苗对应的儿童
    filterChildId: null // 筛选的儿童ID（从首页传入）
  },

  onLoad(options) {
    // 获取当前选中的儿童
    const app = getApp()
    const currentChild = app.getCurrentChild()

    if (currentChild) {
      this.setData({
        filterChildId: currentChild.id
      })
    }

    // 如果URL传入了childId参数，优先使用传入的
    if (options.childId) {
      this.setData({
        filterChildId: parseInt(options.childId)
      })
    }
  },

  onShow() {
    this.loadAllChildrenPlans()
  },

  // 加载所有儿童的已购方案
  async loadAllChildrenPlans() {
    this.setData({ loading: true })

    try {
      const app = getApp()
      const userInfo = app.globalData.userInfo

      if (!userInfo) {
        wx.showToast({
          title: '请先登录',
          icon: 'none'
        })
        return
      }

      // 获取所有儿童的已购方案
      const data = await planApi.getChildrenPurchasedPlans(userInfo.id)

      const childrenPlans = []
      const noPlanChildren = []

      // 遍历每个儿童
      for (const childData of (data || [])) {
        const child = childData.child
        const plans = childData.plans || []

        // 如果设置了筛选儿童ID，只处理该儿童
        if (this.data.filterChildId && child.id !== this.data.filterChildId) {
          continue
        }

        // 查找有效方案（已支付状态）
        const activePlan = plans.find(p => p.status === 1)

        if (activePlan) {
          // 获取方案详情和疫苗列表
          try {
            const planDetail = await planApi.getPlanDetailWithItems(activePlan.id)

            // 获取库存信息
            let stockMap = {}
            try {
              const stockList = await inventoryApi.getAllStock()
              // 构建疫苗ID到库存信息的映射
              stockList.forEach(stock => {
                stockMap[stock.vaccineId] = stock
              })
            } catch (error) {
              console.error('查询库存失败:', error)
            }

            // 显示所有疫苗（包括已接种、待接种、已跳过）
            const allItems = (planDetail.items || [])
              .map(item => {
                const stock = stockMap[item.vaccineId]
                return {
                  ...item,
                  // 格式化建议接种年龄，使用 suggestedMonth 字段
                  suggestedAgeText: this.formatAge(item.suggestedMonth),
                  // 映射价格字段
                  price: item.vaccinePrice,
                  // 添加库存状态
                  stockStatus: stock ? stock.stockStatus : null,
                  stockStatusText: stock ? stock.stockStatusText : null,
                  stockAvailable: stock ? stock.totalAvailable : 0
                }
              })
              // 按建议月龄排序
              .sort((a, b) => (a.suggestedMonth || 0) - (b.suggestedMonth || 0))

            // 处理方案外接种记录
            const outsideRecords = (planDetail.outsideRecords || []).map(record => ({
              ...record,
              vaccineTypeText: record.vaccineType === 1 ? '一类疫苗' : '二类疫苗',
              doseText: `第${record.doseNumber}剂${record.totalDoses ? `（共${record.totalDoses}剂）` : ''}`
            }))

            // 按年龄段分组
            const ageGroups = this.groupByAge(allItems)

            // 计算完成率
            const completedCount = allItems.filter(item => item.status === 1).length
            const totalCount = allItems.length
            const completionRate = totalCount > 0 ? Math.round((completedCount / totalCount) * 100) : 0

            childrenPlans.push({
              pendingCount: allItems.filter(item => item.status === 0).length,
              completedCount,
              completionRate,
              child: {
                ...child,
                ageText: calculateAge(child.birthDate) // 添加格式化的年龄文本
              },
              plan: planDetail.plan || activePlan,
              items: allItems,
              outsideRecords, // 添加方案外接种记录
              ageGroups,
              expanded: true // 默认展开
            })
          } catch (e) {
            console.error('获取方案详情失败:', e)
          }
        } else {
          // 没有有效方案的儿童
          noPlanChildren.push({
            ...child,
            ageText: calculateAge(child.birthDate) // 添加格式化的年龄文本
          })
        }
      }

      this.setData({
        childrenPlans,
        noPlanChildren,
        loading: false
      })
    } catch (error) {
      console.error('加载接种计划失败:', error)
      this.setData({
        childrenPlans: [],
        noPlanChildren: [],
        loading: false
      })
    }
  },

  // 格式化月龄显示
  formatAge(months) {
    if (!months && months !== 0) return '出生时'
    if (months === 0) return '出生时'
    if (months < 12) return `${months}月龄`
    const years = Math.floor(months / 12)
    const remainMonths = months % 12
    if (remainMonths === 0) return `${years}岁`
    return `${years}岁${remainMonths}月`
  },

  // 按年龄段分组
  groupByAge(items) {
    const groups = [
      { ageRange: '0-6月龄', minMonth: 0, maxMonth: 6, vaccines: [] },
      { ageRange: '7-12月龄', minMonth: 7, maxMonth: 12, vaccines: [] },
      { ageRange: '1-2岁', minMonth: 13, maxMonth: 24, vaccines: [] },
      { ageRange: '2-3岁', minMonth: 25, maxMonth: 36, vaccines: [] },
      { ageRange: '3-6岁', minMonth: 37, maxMonth: 72, vaccines: [] },
      { ageRange: '6岁以上', minMonth: 73, maxMonth: 999, vaccines: [] }
    ]

    items.forEach(item => {
      const month = item.suggestedMonth || 0
      const group = groups.find(g => month >= g.minMonth && month <= g.maxMonth)
      if (group) {
        group.vaccines.push(item)
      }
    })

    // 只返回有疫苗的分组，并计算每组的统计数据
    return groups
      .filter(g => g.vaccines.length > 0)
      .map(g => ({
        ageRange: g.ageRange,
        vaccines: g.vaccines,
        totalCount: g.vaccines.length,
        completedCount: g.vaccines.filter(v => v.status === 1).length
      }))
  },

  // 切换展开/折叠
  toggleExpand(e) {
    const index = e.currentTarget.dataset.index
    const expanded = this.data.childrenPlans[index].expanded

    this.setData({
      [`childrenPlans[${index}].expanded`]: !expanded
    })
  },

  // 预约接种
  handleAppointment(e) {
    const item = e.currentTarget.dataset.item
    let child = e.currentTarget.dataset.child

    // 如果没有传递child参数，使用selectedChild（从弹窗点击的情况）
    if (!child && this.data.selectedChild) {
      child = this.data.selectedChild
    }

    if (!child) {
      wx.showToast({
        title: '儿童信息缺失',
        icon: 'none'
      })
      return
    }

    // 设置当前儿童
    const app = getApp()
    app.setCurrentChild(child)

    // 关闭弹窗
    this.closeVaccineDetail()

    wx.navigateTo({
      url: `/pages/appointment/clinic/clinic?vaccineId=${item.vaccineId}&vaccineName=${item.vaccineName}&doseNumber=${item.doseNumber || 1}`
    })
  },

  // 跳转去购买方案
  goToPurchasePlan(e) {
    const child = e.currentTarget.dataset.child

    // 设置当前儿童
    const app = getApp()
    app.setCurrentChild(child)

    wx.navigateTo({
      url: '/pages/plan-templates/index'
    })
  },

  // 添加儿童
  goAddChild() {
    wx.navigateTo({
      url: '/pages/child/add/add'
    })
  },

  // 显示疫苗详情
  showVaccineInfo(e) {
    const item = e.currentTarget.dataset.item
    const child = e.currentTarget.dataset.child

    this.setData({
      selectedVaccine: item,
      selectedChild: child,
      showVaccineDetail: true
    })
  },

  // 关闭疫苗详情弹窗
  closeVaccineDetail() {
    this.setData({
      showVaccineDetail: false,
      selectedVaccine: null,
      selectedChild: null
    })
  },

  // 跳转到接种记录页面
  goToRecords(e) {
    const child = e.currentTarget.dataset.child

    if (!child) {
      wx.showToast({
        title: '儿童信息缺失',
        icon: 'none'
      })
      return
    }

    // 设置当前儿童
    const app = getApp()
    app.setCurrentChild(child)

    // 跳转到接种记录页面（使用 navigateTo，因为不是 tabBar 页面）
    wx.navigateTo({
      url: '/pages/record/record'
    })
  }
})
