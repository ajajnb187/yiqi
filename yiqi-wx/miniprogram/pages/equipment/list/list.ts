import { getEquipmentPage, searchEquipment, getEquipmentByCategory } from '../../../api/equipment'
import { getTopCategories } from '../../../api/category'
import { getImageUrl } from '../../../utils/image'

Page({
  data: {
    equipments: [] as any[],
    categories: [] as any[],
    currentCategory: 0,
    keyword: '',
    loading: false,
    finished: false,
    page: {
      current: 1,
      size: 10,
      total: 0
    }
  },

  onLoad(options: any) {
    const { categoryId, keyword } = options
    if (categoryId) {
      this.setData({ currentCategory: parseInt(categoryId) })
    }
    if (keyword) {
      this.setData({ keyword })
    }
    this.loadCategories()
    this.loadEquipments()
  },

  // 加载分类
  async loadCategories() {
    try {
      const res = await getTopCategories()
      this.setData({
        categories: [{ id: 0, categoryName: '全部' }, ...(res.data || [])]
      })
    } catch (error) {
      console.error('加载分类失败:', error)
    }
  },

  // 加载设备列表
  async loadEquipments(loadMore = false) {
    if (this.data.loading || this.data.finished) return

    this.setData({ loading: true })

    try {
      const { current, size } = this.data.page
      const { keyword, currentCategory } = this.data
      const page = loadMore ? current + 1 : 1

      let res
      if (keyword) {
        res = await searchEquipment(keyword)
        res = { data: { records: res.data, total: (res.data && res.data.length) || 0 } }
      } else if (currentCategory > 0) {
        res = await getEquipmentByCategory(currentCategory)
        res = { data: { records: res.data, total: (res.data && res.data.length) || 0 } }
      } else {
        res = await getEquipmentPage({ current: page, size })
      }

      const records = (res.data && res.data.records) || []
      const total = (res.data && res.data.total) || 0

      // 处理图片URL（与首页一致）
      const equipments = records.map((item: any) => ({
        ...item,
        imageUrl: getImageUrl(item.images)
      }))

      this.setData({
        equipments: loadMore ? [...this.data.equipments, ...equipments] : equipments,
        'page.current': page,
        'page.total': total,
        finished: records.length < size,
        loading: false
      })
    } catch (error) {
      console.error('加载设备失败:', error)
      this.setData({ loading: false })
    }
  },

  // 切换分类
  onCategoryChange(e: any) {
    const { id } = e.currentTarget.dataset
    this.setData({
      currentCategory: id,
      equipments: [],
      finished: false,
      'page.current': 1
    })
    this.loadEquipments()
  },

  // 搜索
  onSearchInput(e: any) {
    this.setData({ keyword: e.detail.value })
  },

  onSearch() {
    this.setData({
      equipments: [],
      finished: false,
      'page.current': 1
    })
    this.loadEquipments()
  },

  // 查看详情
  goToDetail(e: any) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({
      url: `/pages/equipment/detail/detail?id=${id}`
    })
  },

  // 触底加载更多
  onReachBottom() {
    this.loadEquipments(true)
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.setData({
      equipments: [],
      finished: false,
      'page.current': 1
    })
    this.loadEquipments().then(() => {
      wx.stopPullDownRefresh()
    })
  }
})
