import { getFaqs, searchDocuments } from '../../../api/help'

Page({
  data: {
    documents: [] as any[],
    keyword: ''
  },

  onLoad() {
    this.loadDocuments()
  },

  async loadDocuments() {
    try {
      const res = await getFaqs()
      this.setData({ documents: res.data || [] })
    } catch (error) {
      console.error('加载帮助文档失败:', error)
    }
  },

  onSearchInput(e: any) {
    this.setData({ keyword: e.detail.value })
  },

  async onSearch() {
    if (!this.data.keyword) {
      this.loadDocuments()
      return
    }

    try {
      const res = await searchDocuments(this.data.keyword)
      this.setData({ documents: res.data || [] })
    } catch (error) {
      console.error('搜索失败:', error)
    }
  },

  goToDetail(e: any) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({ url: `/pages/help/detail/detail?id=${id}` })
  }
})
