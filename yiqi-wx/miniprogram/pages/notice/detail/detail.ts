import { getNoticeDetail } from '../../../api/notice'

Page({
  data: {
    id: 0,
    notice: null as any
  },

  onLoad(options: any) {
    const { id } = options
    this.setData({ id: parseInt(id) })
    this.loadDetail()
  },

  async loadDetail() {
    try {
      const res = await getNoticeDetail(this.data.id)
      this.setData({ notice: res.data })
    } catch (error) {
      console.error('加载通知详情失败:', error)
    }
  }
})
