/**
 * 实体类型定义 - 与后端实体类完全对应
 */

/**
 * 用户实体
 */
export interface User {
  id?: number
  username: string
  password?: string
  realName?: string
  phone?: string
  email?: string
  avatar?: string
  identityType?: string  // TEACHER教师,STUDENT学生,RESEARCHER科研人员,EXTERNAL外部用户
  college?: string
  department?: string
  studentId?: string
  researchField?: string
  status?: number  // 0禁用，1正常
  isVerified?: number  // 0未认证，1已认证
  createTime?: string
  updateTime?: string
  lastLoginTime?: string
  role?: string  // 用于前端判断，不映射到数据库
}

/**
 * 设备实体
 */
export interface Equipment {
  id?: number
  equipmentName: string
  equipmentCode?: string
  categoryId?: number
  model?: string
  manufacturer?: string
  country?: string
  assetNumber?: string
  specifications?: string
  features?: string
  accessories?: string
  purchaseDate?: string
  installationDate?: string
  factoryDate?: string
  purchasePrice?: number
  contactPerson?: string
  contactPhone?: string
  contactEmail?: string
  location?: string
  college?: string
  responsiblePerson?: string
  status?: string  // AVAILABLE可用,IN_USE使用中,MAINTENANCE维护中,FAULT故障,OFFLINE下线
  isShared?: number  // 0否，1是
  needTraining?: number  // 0否，1是
  needApproval?: number  // 0否，1是
  supportSample?: number  // 0否，1是
  images?: string
  instructionUrl?: string
  viewCount?: number
  reservationCount?: number
  usageTime?: number
  rating?: number
  createTime?: string
  updateTime?: string
}

/**
 * 设备分类实体
 */
export interface EquipmentCategory {
  id?: number
  categoryName: string
  categoryCode?: string
  parentId?: number
  level?: number
  sortOrder?: number
  icon?: string
  description?: string
  createTime?: string
  updateTime?: string
}

/**
 * 预约记录实体
 */
export interface Reservation {
  id?: number
  reservationCode?: string
  equipmentId: number
  userId: number
  projectId?: number
  reservationType?: string  // SELF_SERVICE自主使用,SAMPLE送样,ASSISTED辅助测试
  startTime: string
  endTime: string
  purpose?: string
  sampleInfo?: string
  specialRequirements?: string
  status?: string  // PENDING待审核,APPROVED已通过,REJECTED已拒绝,CANCELLED已取消,IN_PROGRESS进行中,COMPLETED已完成,OVERTIME超时,EARLY_FINISH提前结束
  approvalOpinion?: string
  approverId?: number
  approvalTime?: string
  actualStartTime?: string
  actualEndTime?: string
  actualDuration?: number
  fee?: number
  isPaid?: number  // 0否，1是
  isLate?: number  // 0否，1是
  isEarlyLeave?: number  // 0否，1是
  isOvertime?: number  // 0否，1是
  isReviewed?: number  // 0否，1是
  remark?: string
  createTime?: string
  updateTime?: string
}

/**
 * 培训课程实体
 */
export interface Training {
  id?: number
  title: string
  level?: string  // 基础、中级、高级
  equipmentId?: number
  trainer?: string
  trainingDate?: string
  startTime?: string
  endTime?: string
  location?: string
  capacity?: number
  enrolledCount?: number
  content?: string
  requirements?: string
  status?: string  // UPCOMING待开始,ONGOING进行中,COMPLETED已完成,CANCELLED已取消
  images?: string
  createTime?: string
  updateTime?: string
}

/**
 * 培训报名记录实体
 */
export interface TrainingEnrollment {
  id?: number
  trainingId: number
  userId: number
  status?: string  // ENROLLED已报名,ATTENDED已参加,PASSED已通过,FAILED未通过,CANCELLED已取消
  attendanceTime?: string
  score?: number
  certificateUrl?: string
  remark?: string
  createTime?: string
  updateTime?: string
}

/**
 * 通知公告实体
 */
export interface Notice {
  id?: number
  title: string
  content: string
  noticeType?: string  // SYSTEM系统公告,EQUIPMENT设备公告,TRAINING培训通知,MAINTENANCE维护通知,OTHER其他
  equipmentId?: number
  summary?: string
  priority?: string  // NORMAL普通，HIGH重要
  isTop?: number  // 0否，1是
  isPublished?: number  // 0否，1是
  viewCount?: number
  publisherId?: number
  publishTime?: string
  createTime?: string
  updateTime?: string
}

/**
 * 收藏实体
 */
export interface Favorite {
  id?: number
  userId: number
  equipmentId: number
  createTime?: string
}

/**
 * 咨询记录实体
 */
export interface Consultation {
  id?: number
  equipmentId: number
  userId?: number
  name: string
  phone: string
  message: string
  status?: string  // PENDING待处理,REPLIED已回复,CLOSED已关闭
  reply?: string
  repliedBy?: number
  repliedAt?: string
  createTime?: string
  updateTime?: string
}

/**
 * 留言反馈实体
 */
export interface Feedback {
  id?: number
  userId?: number
  feedbackType?: string  // SUGGESTION建议,COMPLAINT投诉,BUG问题,OTHER其他
  title?: string
  content: string
  images?: string
  contactInfo?: string
  status?: string  // PENDING待处理,PROCESSING处理中,COMPLETED已完成,CLOSED已关闭
  reply?: string
  replyTime?: string
  replierId?: number
  createTime?: string
  updateTime?: string
}

/**
 * 帮助文档实体
 */
export interface HelpDocument {
  id?: number
  title: string
  content: string
  docType?: string  // GUIDE使用指南, FAQ常见问题, VIDEO视频教程, DOWNLOAD文档下载, RULE规章制度
  category?: string
  sortOrder?: number
  viewCount?: number
  isPublished?: number  // 0否，1是
  createTime?: string
  updateTime?: string
}

/**
 * 设备收费标准实体
 */
export interface EquipmentFee {
  id?: number
  equipmentId: number
  userType: string  // INTERNAL校内,EXTERNAL校外
  chargeType: string  // HOUR按小时,SAMPLE按样品,TIMES按次
  unitPrice: number
  unit?: string
  minChargeTime?: number
  description?: string
  isActive?: number  // 0否，1是
  createTime?: string
  updateTime?: string
}

/**
 * 分页请求参数
 */
export interface PageParams {
  current?: number
  size?: number
}

/**
 * 分页响应数据
 */
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages?: number
}

/**
 * API响应结构
 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}
