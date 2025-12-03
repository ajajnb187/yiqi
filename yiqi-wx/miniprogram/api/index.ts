/**
 * API统一导出文件
 * 方便在页面中统一导入使用
 */

// 用户相关
import * as userApi from './user'
export { userApi }

// 设备分类相关
import * as categoryApi from './category'
export { categoryApi }

// 设备相关
import * as equipmentApi from './equipment'
export { equipmentApi }

// 设备收费标准相关
import * as equipmentFeeApi from './equipmentFee'
export { equipmentFeeApi }

// 预约相关
import * as reservationApi from './reservation'
export { reservationApi }

// 培训相关
import * as trainingApi from './training'
export { trainingApi }

// 收藏相关
import * as favoriteApi from './favorite'
export { favoriteApi }

// 咨询相关
import * as consultationApi from './consultation'
export { consultationApi }

// 聊天相关
import * as chatApi from './chat'
export { chatApi }

// 反馈相关
import * as feedbackApi from './feedback'
export { feedbackApi }

// 文件上传相关
import * as fileApi from './file'
export { fileApi }

// 帮助中心相关
import * as helpApi from './help'
export { helpApi }

// 通知公告相关
import * as noticeApi from './notice'
export { noticeApi }

// 统计相关
import * as statisticsApi from './statistics'
export { statisticsApi }

// AI智能助手相关
import * as aiApi from './ai'
export { aiApi }
