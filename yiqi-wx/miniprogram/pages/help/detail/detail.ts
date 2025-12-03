import { getDocumentDetail } from '../../../api/help'

Page({
  data: {
    id: 0,
    document: null as any
  },

  onLoad(options: any) {
    const { id } = options
    this.setData({ id: parseInt(id) })
    this.loadDetail()
  },

  async loadDetail() {
    try {
      const res = await getDocumentDetail(this.data.id)
      this.setData({ document: res.data })
    } catch (error) {
      console.error('加载文档失败:', error)
    }
  }
})
