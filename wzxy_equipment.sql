/*
 Navicat Premium Data Transfer

 Source Server         : 本机
 Source Server Type    : MySQL
 Source Server Version : 80043
 Source Host           : localhost:3306
 Source Schema         : wzxy_equipment

 Target Server Type    : MySQL
 Target Server Version : 80043
 File Encoding         : 65001

 Date: 03/12/2025 21:55:59
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for chat_message
-- ----------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `session_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '会话ID',
  `equipment_id` bigint NOT NULL COMMENT '设备ID',
  `sender_id` bigint NOT NULL COMMENT '发送者ID',
  `receiver_id` bigint NULL DEFAULT NULL COMMENT '接收者ID',
  `sender_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '发送者类型：USER用户,ADMIN管理员',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息内容',
  `message_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'TEXT' COMMENT '消息类型：TEXT文本,IMAGE图片,FILE文件',
  `is_read` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_id`(`session_id` ASC) USING BTREE,
  INDEX `idx_equipment_id`(`equipment_id` ASC) USING BTREE,
  INDEX `idx_sender_id`(`sender_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '聊天消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_message
-- ----------------------------
INSERT INTO `chat_message` VALUES (1, '1_3', 1, 3, NULL, 'USER', '你好', 'TEXT', 1, '2025-11-26 19:22:18');
INSERT INTO `chat_message` VALUES (2, '1_3', 1, 3, NULL, 'USER', '111', 'TEXT', 1, '2025-11-26 19:26:08');
INSERT INTO `chat_message` VALUES (3, '2_3', 2, 3, NULL, 'USER', '11111', 'TEXT', 1, '2025-11-26 20:43:37');
INSERT INTO `chat_message` VALUES (4, '1_3', 1, 3, NULL, 'ADMIN', '111', 'TEXT', 1, '2025-11-26 21:05:30');
INSERT INTO `chat_message` VALUES (5, '1_3', 1, 3, NULL, 'ADMIN', '先', 'TEXT', 1, '2025-11-26 21:05:57');
INSERT INTO `chat_message` VALUES (6, '1_3', 1, 3, NULL, 'ADMIN', '1', 'TEXT', 1, '2025-11-26 21:06:07');
INSERT INTO `chat_message` VALUES (7, '1_3', 1, 3, NULL, 'ADMIN', '1', 'TEXT', 1, '2025-11-26 21:06:59');
INSERT INTO `chat_message` VALUES (8, '1_3', 1, 3, NULL, 'USER', '121', 'TEXT', 1, '2025-11-26 21:32:21');
INSERT INTO `chat_message` VALUES (9, '3_1', 3, 1, NULL, 'USER', '你好', 'TEXT', 0, '2025-11-27 01:00:42');
INSERT INTO `chat_message` VALUES (10, '3_1', 3, 1, NULL, 'ADMIN', 'hello', 'TEXT', 0, '2025-11-27 01:00:54');
INSERT INTO `chat_message` VALUES (11, '3_1', 3, 1, NULL, 'USER', '你好', 'TEXT', 0, '2025-11-27 01:03:30');
INSERT INTO `chat_message` VALUES (12, '3_1', 3, 1, NULL, 'ADMIN', 'hello', 'TEXT', 0, '2025-11-27 01:03:39');
INSERT INTO `chat_message` VALUES (13, '3_1', 3, 1, NULL, 'USER', '你好', 'TEXT', 0, '2025-11-27 01:07:35');
INSERT INTO `chat_message` VALUES (14, '3_1', 3, 1, NULL, 'ADMIN', '嗨', 'TEXT', 0, '2025-11-27 01:07:57');
INSERT INTO `chat_message` VALUES (15, '1_3', 1, 3, NULL, 'USER', '你好吗', 'TEXT', 1, '2025-12-01 02:16:07');

-- ----------------------------
-- Table structure for consultation
-- ----------------------------
DROP TABLE IF EXISTS `consultation`;
CREATE TABLE `consultation`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '咨询ID',
  `equipment_id` bigint NOT NULL COMMENT '设备ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '用户ID（如果已登录）',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系人姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系电话',
  `message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '咨询内容',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待处理,REPLIED已回复,CLOSED已关闭',
  `reply` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '回复内容',
  `replied_by` bigint NULL DEFAULT NULL COMMENT '回复人ID',
  `replied_at` datetime NULL DEFAULT NULL COMMENT '回复时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_equipment_id`(`equipment_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '咨询记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of consultation
-- ----------------------------

-- ----------------------------
-- Table structure for download_file
-- ----------------------------
DROP TABLE IF EXISTS `download_file`;
CREATE TABLE `download_file`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `file_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件名称',
  `file_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件URL',
  `file_size` bigint NULL DEFAULT NULL COMMENT '文件大小（字节）',
  `file_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件类型',
  `equipment_id` bigint NULL DEFAULT NULL COMMENT '关联设备ID',
  `category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分类',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件描述',
  `download_count` int NULL DEFAULT 0 COMMENT '下载次数',
  `uploader_id` bigint NULL DEFAULT NULL COMMENT '上传人ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_equipment`(`equipment_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文档下载表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of download_file
-- ----------------------------
INSERT INTO `download_file` VALUES (1, '扫描电子显微镜操作手册.pdf', '/files/manuals/sem_manual.pdf', 5242880, 'PDF', 1, '操作手册', 'JSM-7800F详细操作说明', 456, 1, '2025-11-25 22:42:33');
INSERT INTO `download_file` VALUES (2, 'X射线衍射仪使用说明.pdf', '/files/manuals/xrd_manual.pdf', 3145728, 'PDF', 3, '操作手册', 'D8 Advance使用指南', 328, 1, '2025-11-25 22:42:33');
INSERT INTO `download_file` VALUES (3, '设备预约申请表.docx', '/files/forms/reservation_form.docx', 102400, 'DOCX', NULL, '表格下载', '设备预约申请表模板', 892, 1, '2025-11-25 22:42:33');
INSERT INTO `download_file` VALUES (4, '样品送检登记表.xlsx', '/files/forms/sample_form.xlsx', 81920, 'XLSX', NULL, '表格下载', '样品送检登记表', 567, 1, '2025-11-25 22:42:33');

-- ----------------------------
-- Table structure for equipment
-- ----------------------------
DROP TABLE IF EXISTS `equipment`;
CREATE TABLE `equipment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '设备ID',
  `equipment_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '设备名称',
  `equipment_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '设备编号',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `model` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '设备型号',
  `manufacturer` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '生产厂家',
  `country` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '制造国家',
  `asset_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资产编号',
  `specifications` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '主要规格及技术指标',
  `features` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '主要功能及特色',
  `accessories` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '主要附件及配置',
  `purchase_date` date NULL DEFAULT NULL COMMENT '购置日期',
  `installation_date` date NULL DEFAULT NULL COMMENT '入网日期',
  `factory_date` date NULL DEFAULT NULL COMMENT '出厂日期',
  `purchase_price` decimal(15, 2) NULL DEFAULT NULL COMMENT '购置价格（元）',
  `contact_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系邮箱',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '放置地点',
  `college` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属学院',
  `responsible_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资产负责人',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'AVAILABLE' COMMENT '设备状态：AVAILABLE可用,IN_USE使用中,MAINTENANCE维护中,FAULT故障,OFFLINE下线',
  `is_shared` tinyint NULL DEFAULT 1 COMMENT '是否共享：0否，1是',
  `need_training` tinyint NULL DEFAULT 1 COMMENT '是否需要培训：0否，1是',
  `need_approval` tinyint NULL DEFAULT 1 COMMENT '是否需要审批：0否，1是',
  `support_sample` tinyint NULL DEFAULT 1 COMMENT '是否支持送样：0否，1是',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '设备图片（JSON数组）',
  `instruction_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '使用说明文档URL',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览次数',
  `reservation_count` int NULL DEFAULT 0 COMMENT '预约次数',
  `usage_time` int NULL DEFAULT 0 COMMENT '累计使用时长（小时）',
  `rating` decimal(3, 2) NULL DEFAULT 5.00 COMMENT '平均评分',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `equipment_code`(`equipment_code` ASC) USING BTREE,
  INDEX `idx_category`(`category_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_college`(`college` ASC) USING BTREE,
  INDEX `idx_code`(`equipment_code` ASC) USING BTREE,
  FULLTEXT INDEX `idx_name_specs`(`equipment_name`, `specifications`)
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '设备信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of equipment
-- ----------------------------
INSERT INTO `equipment` VALUES (1, '扫描电子显微镜', 'EQ2024001', 1, 'JSM-7800F', '日本电子株式会社', '日本', NULL, '分辨率：1.0nm@15kV；放大倍数：25~1,000,000倍；加速电压：0.01~30kV', '超高分辨率成像、低电压高分辨观察、多种信号探测器', NULL, '2022-03-15', NULL, NULL, 3500000.00, '张教授', '0774-5820001', NULL, '实验楼A301', '物理科学与工程技术学院', '张教授', 'AVAILABLE', 1, 1, 1, 1, 'https://gdyjzx.csu.edu.cn/__local/0/4F/04/B869BD2F566E3EA67BF4637DF78_DF342F88_7C16C.jpg', NULL, 2384, 160, 0, 4.80, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment` VALUES (2, '透射电子显微镜', 'EQ2024002', 1, 'JEM-2100', '日本电子株式会社', '日本', NULL, '加速电压：200kV；点分辨率：0.23nm；晶格分辨率：0.14nm', '高分辨率、多功能、易操作', NULL, '2021-06-20', NULL, NULL, 4200000.00, '李教授', '0774-5820002', NULL, '实验楼A302', '物理科学与工程技术学院', '李教授', 'AVAILABLE', 1, 1, 1, 1, 'https://gdyjzx.csu.edu.cn/__local/0/4F/04/B869BD2F566E3EA67BF4637DF78_DF342F88_7C16C.jpg', NULL, 1993, 134, 1, 4.90, '2025-11-25 22:42:33', '2025-11-25 23:20:42');
INSERT INTO `equipment` VALUES (3, 'X射线衍射仪', 'EQ2024003', 3, 'D8 Advance', '德国布鲁克', '德国', NULL, '功率：3kW；角度精度：±0.0001°；2θ范围：-110°~168°', '高精度、自动化程度高、多功能扩展', NULL, '2022-09-10', NULL, NULL, 2800000.00, '王教授', '0774-5820003', NULL, '实验楼B201', '化学化工学院', '王教授', 'AVAILABLE', 1, 1, 1, 1, 'data:image/jpeg;base64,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', NULL, 1589, 98, 0, 4.70, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment` VALUES (4, '高效液相色谱仪', 'EQ2024004', 5, 'Agilent 1260', '安捷伦科技', '美国', NULL, '流速范围：0.001~10mL/min；压力上限：600bar；检测器：UV-VIS', '高灵敏度、高分离度、自动进样', NULL, '2023-01-15', NULL, NULL, 580000.00, '赵教授', '0774-5820004', NULL, '实验楼C101', '化学化工学院', '赵教授', 'AVAILABLE', 1, 1, 1, 1, '/images/2025/11/26/cb54256cefd14ca5b660d5145abd6116.jpg', NULL, 1331, 87, 0, 4.60, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment` VALUES (5, '原子力显微镜', 'EQ2024005', 7, 'SPM-9700', '岛津制作所', '日本', NULL, '扫描范围：125μm×125μm；Z轴范围：10μm；分辨率：0.1nm', '非接触模式、轻敲模式、接触模式多种工作模式', NULL, '2022-11-25', NULL, NULL, 1850000.00, '孙教授', '0774-5820005', NULL, '实验楼A401', '物理科学与工程技术学院', '孙教授', 'AVAILABLE', 1, 1, 1, 1, 'https://gdyjzx.csu.edu.cn/__local/0/4F/04/B869BD2F566E3EA67BF4637DF78_DF342F88_7C16C.jpg', NULL, 1129, 72, 0, 4.50, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment` VALUES (6, '气相色谱质谱联用仪', 'EQ2024006', 2, 'GCMS-QP2020', '岛津制作所', '日本', NULL, '质量范围：m/z 1.5~1090；灵敏度：1pg辛基酚S/N≥1000', '高灵敏度、高分离度、自动化分析', NULL, '2023-03-20', NULL, NULL, 950000.00, '周教授1', '0774-5820006', NULL, '实验楼C201', '化学化工学院', '周教授', 'AVAILABLE', 1, 1, 1, 1, '/images/2025/12/03/0c5f31b270444d90965076fe130f34f5.jpg', NULL, 989, 65, 0, 4.70, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment` VALUES (7, '核磁共振波谱仪', 'EQ2024007', 6, 'AVANCE III HD 500', '布鲁克', '德国', NULL, '磁场强度：11.7T；共振频率：500MHz；样品管直径：5mm', '高分辨率、高灵敏度、多核观测', NULL, '2021-08-30', NULL, NULL, 6800000.00, '郑教授', '0774-5820007', NULL, '实验楼D301', '化学化工学院', '郑教授', 'MAINTENANCE', 1, 1, 1, 1, '[\"https://img1.baidu.com/it/u=3994144986,482209597&fm=253&fmt=auto&app=138&f=JPEG?w=889&h=500\"]', NULL, 2150, 142, 0, 4.90, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment` VALUES (8, '红外光谱仪', 'EQ2024008', 4, 'Nicolet iS50', '赛默飞世尔', '美国', NULL, '波数范围：7800~350cm⁻¹；分辨率：优于0.09cm⁻¹', 'ATR、透射、反射多种测试模式', NULL, '2023-05-10', NULL, NULL, 450000.00, '吴教授', '0774-5820008', NULL, '实验楼C102', '化学化工学院', '吴教授', 'AVAILABLE', 1, 1, 1, 1, '[\"https://img0.baidu.com/it/u=1598341292,3455337808&fm=253&fmt=auto&app=138&f=JPEG?w=889&h=500\"]', NULL, 856, 54, 0, 4.40, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment` VALUES (9, '差示扫描量热仪', 'EQ2024009', 8, 'DSC 214', '耐驰仪器', '德国', NULL, '温度范围：-170~600℃；升温速率：0.001~100K/min', '高精度、宽温度范围、自动化控制', NULL, '2022-07-18', NULL, NULL, 380000.00, '冯教授', '0774-5820009', NULL, '实验楼B301', '资源环境与材料学院', '冯教授', 'AVAILABLE', 1, 1, 1, 1, '[\"https://img1.baidu.com/it/u=1766979249,2766503842&fm=253&fmt=auto&app=138&f=JPEG?w=889&h=500\"]', NULL, 745, 48, 0, 4.30, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment` VALUES (10, '激光共聚焦显微镜', 'EQ2024010', 7, 'LSM 880', '卡尔蔡司', '德国', NULL, '物镜：5X~100X；激光：405/488/561/633nm；分辨率：120nm(XY)', '高分辨率、多通道成像、活细胞成像', NULL, '2023-02-28', NULL, NULL, 3200000.00, '陈教授', '0774-5820010', NULL, '实验楼E201', '生命科学与技术学院', '陈教授', 'AVAILABLE', 1, 1, 1, 1, '[\"https://img2.baidu.com/it/u=3819162837,2964505961&fm=253&fmt=auto&app=138&f=JPEG?w=889&h=500\"]', NULL, 1456, 96, 0, 4.80, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment` VALUES (11, '电感耦合等离子体质谱仪', 'EQ2024011', 2, 'iCAP RQ', '赛默飞世尔', '美国', NULL, '质量范围：2~260amu；灵敏度：In<0.3cps/ppb', '高灵敏度、低检出限、抗干扰能力强', NULL, '2022-10-12', NULL, NULL, 2600000.00, '何教授', '0774-5820011', NULL, '实验楼C301', '化学化工学院', '何教授', 'AVAILABLE', 1, 1, 1, 1, '[\"https://img0.baidu.com/it/u=4199643305,1816093527&fm=253&fmt=auto&app=138&f=JPEG?w=889&h=500\"]', NULL, 892, 58, 0, 4.60, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment` VALUES (12, '紫外可见分光光度计', 'EQ2024012', 4, 'UV-2600', '岛津制作所', '日本', NULL, '波长范围：185~900nm；光谱带宽：0.1/0.2/0.5/1/2/5/10nm', '双光束系统、高精度、自动化测量', NULL, '2023-04-15', NULL, NULL, 180000.00, '韩教授', '0774-5820012', NULL, '实验楼C103', '化学化工学院', '韩教授', 'IN_USE', 1, 1, 1, 1, '[\"https://img1.baidu.com/it/u=2133084446,1815030109&fm=253&fmt=auto&app=138&f=JPEG?w=889&h=500\"]', NULL, 1234, 89, 0, 4.50, '2025-11-25 22:42:33', '2025-11-25 22:42:33');

-- ----------------------------
-- Table structure for equipment_category
-- ----------------------------
DROP TABLE IF EXISTS `equipment_category`;
CREATE TABLE `equipment_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `category_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分类编码',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父分类ID',
  `level` int NULL DEFAULT 1 COMMENT '分类层级',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  `icon` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图标',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '分类描述',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent`(`parent_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '设备分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of equipment_category
-- ----------------------------
INSERT INTO `equipment_category` VALUES (1, '电镜仪器', 'EM', 0, 1, 1, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_category` VALUES (2, '质谱仪器', 'MS', 0, 1, 2, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_category` VALUES (3, 'X射线仪器', 'XR', 0, 1, 3, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_category` VALUES (4, '光谱仪器', 'SP', 0, 1, 4, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_category` VALUES (5, '色谱仪器', 'CR', 0, 1, 5, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_category` VALUES (6, '核磁仪器', 'NMR', 0, 1, 6, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_category` VALUES (7, '显微镜及图像分析仪器', 'MI', 0, 1, 7, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_category` VALUES (8, '热分析仪器', 'TA', 0, 1, 8, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_category` VALUES (9, '生化分离分析仪器', 'BA', 0, 1, 9, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_category` VALUES (10, '测量计量仪器', 'MM', 0, 1, 10, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_category` VALUES (11, '能谱仪器', 'ES', 0, 1, 11, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_category` VALUES (12, '其他', 'OTHER', 0, 1, 12, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');

-- ----------------------------
-- Table structure for equipment_fee
-- ----------------------------
DROP TABLE IF EXISTS `equipment_fee`;
CREATE TABLE `equipment_fee`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收费ID',
  `equipment_id` bigint NOT NULL COMMENT '设备ID',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户类型：INTERNAL校内,EXTERNAL校外',
  `charge_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '计费类型：HOUR按小时,SAMPLE按样品,TIMES按次',
  `unit_price` decimal(10, 2) NOT NULL COMMENT '单价',
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '单位',
  `min_charge_time` int NULL DEFAULT NULL COMMENT '最低计费时长（分钟）',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '收费说明',
  `is_active` tinyint NULL DEFAULT 1 COMMENT '是否启用：0否，1是',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_equipment`(`equipment_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '收费标准表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of equipment_fee
-- ----------------------------
INSERT INTO `equipment_fee` VALUES (1, 1, 'INTERNAL', 'HOUR', 200.00, '小时', 30, '校内用户按小时收费，最低半小时起', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_fee` VALUES (2, 1, 'EXTERNAL', 'HOUR', 500.00, '小时', 60, '校外用户按小时收费，最低1小时起', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_fee` VALUES (3, 2, 'INTERNAL', 'HOUR', 250.00, '小时', 60, '校内用户按小时收费，最低1小时起', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_fee` VALUES (4, 2, 'EXTERNAL', 'HOUR', 600.00, '小时', 60, '校外用户按小时收费，最低1小时起', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_fee` VALUES (5, 3, 'INTERNAL', 'TIMES', 150.00, '样品', NULL, '校内用户按样品收费', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_fee` VALUES (6, 3, 'EXTERNAL', 'TIMES', 400.00, '样品', NULL, '校外用户按样品收费', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_fee` VALUES (7, 7, 'INTERNAL', 'HOUR', 300.00, '小时', 60, '校内用户按小时收费，最低1小时起', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_fee` VALUES (8, 7, 'EXTERNAL', 'HOUR', 800.00, '小时', 60, '校外用户按小时收费，最低1小时起', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `equipment_fee` VALUES (9, 6, 'INTERNAL', 'HOUR', 13.00, '小时', 20, '', 1, '2025-12-03 21:17:29', '2025-12-03 21:17:29');
INSERT INTO `equipment_fee` VALUES (10, 6, 'EXTERNAL', 'HOUR', 18.00, '小时', 50, '', 1, '2025-12-03 21:17:29', '2025-12-03 21:17:29');

-- ----------------------------
-- Table structure for equipment_review
-- ----------------------------
DROP TABLE IF EXISTS `equipment_review`;
CREATE TABLE `equipment_review`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `reservation_id` bigint NOT NULL COMMENT '预约ID',
  `equipment_id` bigint NOT NULL COMMENT '设备ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `service_attitude` tinyint NOT NULL COMMENT '服务态度（1-5星）',
  `service_quality` tinyint NOT NULL COMMENT '服务质量（1-5星）',
  `detection_performance` tinyint NOT NULL COMMENT '检测性能（1-5星）',
  `technical_ability` tinyint NOT NULL COMMENT '技术能力（1-5星）',
  `accuracy` tinyint NOT NULL COMMENT '准确性（1-5星）',
  `overall_rating` decimal(3, 2) NOT NULL COMMENT '综合评分',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '评价内容',
  `is_anonymous` tinyint NULL DEFAULT 0 COMMENT '是否匿名：0否，1是',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_reservation`(`reservation_id` ASC) USING BTREE,
  INDEX `idx_equipment`(`equipment_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '设备评价表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of equipment_review
-- ----------------------------
INSERT INTO `equipment_review` VALUES (1, 1, 1, 3, 5, 5, 5, 4, 5, 4.80, '设备性能优异，图像清晰，操作流程规范，管理人员服务态度很好。', 0, '2025-11-25 22:42:33');
INSERT INTO `equipment_review` VALUES (2, 2, 3, 4, 5, 4, 5, 5, 4, 4.60, '数据准确可靠，设备精度高，适合做精密测试，预约流程便捷。', 0, '2025-11-25 22:42:33');

-- ----------------------------
-- Table structure for equipment_status_log
-- ----------------------------
DROP TABLE IF EXISTS `equipment_status_log`;
CREATE TABLE `equipment_status_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `equipment_id` bigint NOT NULL COMMENT '设备ID',
  `old_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '原状态',
  `new_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '新状态',
  `change_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '变更原因',
  `operator_id` bigint NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_equipment`(`equipment_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '设备状态记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of equipment_status_log
-- ----------------------------
INSERT INTO `equipment_status_log` VALUES (1, 7, 'AVAILABLE', 'MAINTENANCE', '例行维护保养', 1, '系统管理员', '2025-11-25 22:42:33');
INSERT INTO `equipment_status_log` VALUES (2, 12, 'AVAILABLE', 'IN_USE', '用户开始使用', 2, '张三', '2025-11-25 22:42:33');
INSERT INTO `equipment_status_log` VALUES (3, 1, 'MAINTENANCE', 'AVAILABLE', '维护完成，恢复使用', 1, '系统管理员', '2025-11-25 22:42:33');

-- ----------------------------
-- Table structure for favorite
-- ----------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `equipment_id` bigint NOT NULL COMMENT '设备ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_equipment`(`user_id` ASC, `equipment_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_equipment`(`equipment_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of favorite
-- ----------------------------
INSERT INTO `favorite` VALUES (4, 4, 1, '2025-11-25 22:42:33');
INSERT INTO `favorite` VALUES (5, 4, 10, '2025-11-25 22:42:33');
INSERT INTO `favorite` VALUES (6, 5, 7, '2025-11-25 22:42:33');
INSERT INTO `favorite` VALUES (7, 5, 10, '2025-11-25 22:42:33');
INSERT INTO `favorite` VALUES (8, 6, 1, '2025-11-25 22:42:33');
INSERT INTO `favorite` VALUES (10, 3, 5, NULL);
INSERT INTO `favorite` VALUES (12, 1, 2, '2025-11-27 00:45:44');
INSERT INTO `favorite` VALUES (13, 3, 2, '2025-12-03 17:26:39');
INSERT INTO `favorite` VALUES (14, 8, 2, '2025-12-03 17:30:11');

-- ----------------------------
-- Table structure for feedback
-- ----------------------------
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `feedback_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：SUGGESTION建议,COMPLAINT投诉,BUG问题,OTHER其他',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '图片（JSON数组）',
  `contact_info` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系方式',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待处理,PROCESSING处理中,COMPLETED已完成,CLOSED已关闭',
  `reply` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '回复内容',
  `reply_time` datetime NULL DEFAULT NULL COMMENT '回复时间',
  `replier_id` bigint NULL DEFAULT NULL COMMENT '回复人ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '留言反馈表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of feedback
-- ----------------------------
INSERT INTO `feedback` VALUES (1, 3, 'SUGGESTION', '建议增加晚上和周末的开放时间', '目前很多设备只在工作日开放，建议能够延长开放时间，特别是增加晚上和周末的预约时段，方便大家安排实验。', NULL, NULL, 'COMPLETED', '感谢您的建议！我们已经协调部分设备管理员，现已开放周末预约时段。晚上时段考虑到安全管理，暂不开放，后续会进一步研究。', '2024-06-10 15:30:00', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `feedback` VALUES (2, 4, 'COMPLAINT', '预约系统偶尔响应较慢', '在预约高峰期，系统响应速度较慢，希望能够优化。', NULL, NULL, 'PROCESSING', NULL, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `feedback` VALUES (3, 5, 'SUGGESTION', '希望能提供更多操作视频教程', '对于一些复杂设备，建议制作详细的操作视频教程，方便大家学习。', NULL, NULL, 'COMPLETED', '好', '2025-11-26 15:30:43', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `feedback` VALUES (4, 3, 'USAGE', '111', '11111', NULL, '15677410862', 'COMPLETED', 'hh', '2025-11-26 15:31:38', 1, NULL, NULL);

-- ----------------------------
-- Table structure for help_document
-- ----------------------------
DROP TABLE IF EXISTS `help_document`;
CREATE TABLE `help_document`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文档ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `doc_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：GUIDE使用指南,FAQ常见问题,RULE规章制度,STANDARD标准文件,OTHER其他',
  `category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分类',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览次数',
  `is_published` tinyint NULL DEFAULT 1 COMMENT '是否发布：0否，1是',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_type`(`doc_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帮助文档表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_document
-- ----------------------------
INSERT INTO `help_document` VALUES (1, '平台使用指南', '# 梧州学院大型仪器设备共享平台使用指南\n\n## 1. 账号注册与登录\n...\n\n## 2. 设备预约流程\n...\n\n## 3. 培训报名\n...', 'GUIDE', '新手入门', 1, 2340, 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `help_document` VALUES (2, '预约常见问题解答', '## Q1: 如何取消预约？\nA: 在\"我的预约\"页面，找到对应预约记录，点击\"取消预约\"按钮。注意：距离预约时间24小时内不能取消。\n\n## Q2: 预约被拒绝怎么办？\nA: 查看拒绝原因，重新选择合适的时间段进行预约。', 'FAQ', '预约相关', 2, 1856, 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `help_document` VALUES (3, '大型仪器设备管理办法', '# 梧州学院大型仪器设备管理办法\n\n第一章 总则\n第二章 设备管理\n第三章 使用规定\n...', 'RULE', '规章制度', 3, 892, 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `help_document` VALUES (4, '设备操作手册', '本手册详细介绍了大型仪器设备的操作流程和注意事项。包括设备启动、参数设置、样品处理、数据采集等完整操作步骤。', 'DOWNLOAD', '操作手册', 1, 120, 1, '2025-11-26 15:48:08', '2025-11-26 15:48:08');
INSERT INTO `help_document` VALUES (5, '安全使用规范', '为确保设备和人员安全，请严格遵守本规范。包括实验室安全守则、设备使用安全要求、应急处理流程等内容。', 'DOWNLOAD', '规范文档', 2, 89, 1, '2025-11-26 15:48:08', '2025-11-26 15:48:08');
INSERT INTO `help_document` VALUES (6, '设备维护指南', '定期维护是保证设备正常运行的关键。本指南包含日常维护、定期保养、故障排查等实用信息。', 'DOWNLOAD', '维护指南', 3, 56, 1, '2025-11-26 15:48:08', '2025-11-26 15:48:08');

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `user_id` bigint NOT NULL COMMENT '接收用户ID',
  `message_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息类型：RESERVATION预约,APPROVAL审批,TRAINING培训,SYSTEM系统,OTHER其他',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `related_id` bigint NULL DEFAULT NULL COMMENT '关联业务ID',
  `is_read` tinyint NULL DEFAULT 0 COMMENT '是否已读：0否，1是',
  `read_time` datetime NULL DEFAULT NULL COMMENT '阅读时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_read`(`is_read` ASC) USING BTREE,
  INDEX `idx_type`(`message_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '消息通知表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES (1, 3, 'APPROVAL', '预约审核通过', '您预约的\"扫描电子显微镜\"（2024-06-15 09:00-11:00）已通过审核，请准时到场使用。', 1, 1, NULL, '2025-11-25 22:42:33');
INSERT INTO `message` VALUES (2, 3, 'TRAINING', '培训报名成功', '您已成功报名\"扫描电子显微镜基础操作培训\"，培训时间：2024-07-05 14:00-17:00，地点：实验楼A301。', 1, 0, NULL, '2025-11-25 22:42:33');
INSERT INTO `message` VALUES (3, 4, 'APPROVAL', '预约审核通过', '您预约的\"X射线衍射仪\"（2024-06-16 14:00-16:00）已通过审核，请准时到场使用。', 2, 1, NULL, '2025-11-25 22:42:33');
INSERT INTO `message` VALUES (4, 5, 'APPROVAL', '预约审核通过', '您预约的\"高效液相色谱仪\"（2024-06-18 10:00-12:00）已通过审核，请准时到场使用。', 3, 1, NULL, '2025-11-25 22:42:33');
INSERT INTO `message` VALUES (5, 6, 'APPROVAL', '预约审核未通过', '您预约的\"扫描电子显微镜\"（2024-06-20 13:00-15:00）审核未通过，原因：该时段已被预约，请重新选择时间。', 4, 0, NULL, '2025-11-25 22:42:33');
INSERT INTO `message` VALUES (6, 3, 'SYSTEM', '系统维护通知', '平台将于本周六（6月22日）凌晨2:00-6:00进行系统维护，期间无法访问，请合理安排时间。', NULL, 0, NULL, '2025-11-25 22:42:33');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `summary` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '通知摘要',
  `notice_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型：SYSTEM系统公告,EQUIPMENT设备公告,TRAINING培训通知,MAINTENANCE维护通知,OTHER其他',
  `equipment_id` bigint NULL DEFAULT NULL COMMENT '关联设备ID（设备公告）',
  `priority` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'NORMAL' COMMENT '优先级：NORMAL普通，HIGH重要',
  `is_top` tinyint NULL DEFAULT 0 COMMENT '是否置顶：0否，1是',
  `is_published` tinyint NULL DEFAULT 0 COMMENT '是否发布：0否，1是',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览次数',
  `publisher_id` bigint NOT NULL COMMENT '发布人ID',
  `publish_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_type`(`notice_type` ASC) USING BTREE,
  INDEX `idx_equipment`(`equipment_id` ASC) USING BTREE,
  INDEX `idx_publish_time`(`publish_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通知公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '关于端午节期间设备使用安排的通知', '各位老师、同学：\n\n根据学校安排，端午节假期（6月10日-12日）期间，部分大型仪器设备暂停开放。如有特殊需求，请提前联系设备负责人。\n\n开放设备清单：\n1. 高效液相色谱仪（实验楼C101）\n2. 紫外可见分光光度计（实验楼C103）\n\n祝大家端午节快乐！\n\n设备管理中心\n2024年6月5日', '各位老师、同学：\n\n根据学校安排，端午节假期（6月10日-12日）期间，部分大型仪器设备暂停开放。如有特殊需求，请提前联系设备负责人。\n\n开放设备清单：\n1. 高效液相色谱仪（实验楼C101）\n2. ', 'SYSTEM', NULL, 'HIGH', 1, 1, 857, 1, '2024-06-05 10:00:00', '2025-11-25 22:42:33', '2025-11-26 15:10:26');
INSERT INTO `notice` VALUES (2, '核磁共振波谱仪维护通知', '因设备例行维护，核磁共振波谱仪将于6月18日-22日暂停使用，请各位老师、同学合理安排实验时间。\n\n维护期间如有紧急需求，请联系郑教授（0774-5820007）。\n\n设备管理中心', '因设备例行维护，核磁共振波谱仪将于6月18日-22日暂停使用，请各位老师、同学合理安排实验时间。\n\n维护期间如有紧急需求，请联系郑教授（0774-5820007）。\n\n设备管理中心', 'EQUIPMENT', NULL, 'HIGH', 1, 1, 434, 1, '2024-06-12 15:30:00', '2025-11-25 22:42:33', '2025-11-26 15:10:26');
INSERT INTO `notice` VALUES (3, '7月份大型仪器设备操作培训计划', '为提高设备使用效率，保障实验安全，现发布7月份培训计划：\n\n1. 扫描电子显微镜培训 - 7月5日\n2. X射线衍射仪培训 - 7月10日\n3. 核磁共振高级应用 - 7月20日\n\n名额有限，请及时报名！', '为提高设备使用效率，保障实验安全，现发布7月份培训计划：\n\n1. 扫描电子显微镜培训 - 7月5日\n2. X射线衍射仪培训 - 7月10日\n3. 核磁共振高级应用 - 7月20日\n\n名额有限，请及时报', 'TRAINING', NULL, 'NORMAL', 0, 1, 625, 1, '2024-06-20 09:00:00', '2025-11-25 22:42:33', '2025-11-26 15:10:26');
INSERT INTO `notice` VALUES (4, '新增激光共聚焦显微镜投入使用', '好消息！我校新采购的激光共聚焦显微镜（LSM 880）已完成安装调试，正式投入使用。\n\n该设备具有高分辨率、多通道成像等功能，欢迎广大师生预约使用。\n\n首次使用需参加操作培训，培训时间另行通知。', '好消息！我校新采购的激光共聚焦显微镜（LSM 880）已完成安装调试，正式投入使用。\n\n该设备具有高分辨率、多通道成像等功能，欢迎广大师生预约使用。\n\n首次使用需参加操作培训，培训时间另行通知。', 'EQUIPMENT', NULL, 'HIGH', 1, 1, 1246, 1, '2024-03-01 14:00:00', '2025-11-25 22:42:33', '2025-11-26 15:10:26');
INSERT INTO `notice` VALUES (5, '关于规范大型仪器预约管理的通知', '为提高设备使用效率，现就预约管理规范如下：\n\n1. 预约需提前1-7天，当天预约需设备负责人同意\n2. 迟到超过15分钟视为爽约，取消预约资格\n3. 无故爽约3次者，将暂停预约权限1个月\n4. 使用结束后请及时填写使用记录\n\n感谢配合呀！', '为提高设备使用效率，现就预约管理规范如下：\n\n1. 预约需提前1-7天，当天预约需设备负责人同意\n2. 迟到超过15分钟视为爽约，取消预约资格\n3. 无故爽约3次者，将暂停预约权限1个月\n4. 使用结', 'SYSTEM', NULL, 'NORMAL', 0, 1, 897, 1, '2024-05-15 10:30:00', '2025-11-25 22:42:33', '2025-11-26 15:10:26');

-- ----------------------------
-- Table structure for project
-- ----------------------------
DROP TABLE IF EXISTS `project`;
CREATE TABLE `project`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '课题ID',
  `project_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课题编号',
  `project_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课题名称',
  `user_id` bigint NOT NULL COMMENT '负责人ID',
  `research_field` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '研究领域',
  `start_date` date NULL DEFAULT NULL COMMENT '开始日期',
  `end_date` date NULL DEFAULT NULL COMMENT '结束日期',
  `budget` decimal(15, 2) NULL DEFAULT NULL COMMENT '预算',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '课题描述',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'ONGOING' COMMENT '状态：ONGOING进行中,COMPLETED已完成,SUSPENDED暂停',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `project_code`(`project_code` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_code`(`project_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '课题管理表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of project
-- ----------------------------
INSERT INTO `project` VALUES (1, 'PRJ2024001', '纳米材料的电化学性能研究', 2, '材料科学', '2024-01-01', '2025-12-31', 500000.00, '研究新型纳米材料在电化学领域的应用', 'ONGOING', '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `project` VALUES (2, 'PRJ2024002', '高分子材料结构表征', 3, '高分子化学', '2024-03-01', '2024-12-31', 300000.00, '利用多种分析手段表征高分子材料微观结构', 'ONGOING', '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `project` VALUES (3, 'PRJ2024003', '生物大分子相互作用机制', 6, '生物化学', '2024-02-15', '2025-02-14', 450000.00, '探究蛋白质与核酸的相互作用', 'ONGOING', '2025-11-25 22:42:33', '2025-11-25 22:42:33');

-- ----------------------------
-- Table structure for project_test
-- ----------------------------
DROP TABLE IF EXISTS `project_test`;
CREATE TABLE `project_test`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `project_id` bigint NOT NULL COMMENT '课题ID',
  `reservation_id` bigint NOT NULL COMMENT '预约ID',
  `equipment_id` bigint NOT NULL COMMENT '设备ID',
  `test_date` date NOT NULL COMMENT '测试日期',
  `test_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '测试结果',
  `data_file_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '数据文件URL',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_project`(`project_id` ASC) USING BTREE,
  INDEX `idx_reservation`(`reservation_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '课题测试记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of project_test
-- ----------------------------

-- ----------------------------
-- Table structure for reservation
-- ----------------------------
DROP TABLE IF EXISTS `reservation`;
CREATE TABLE `reservation`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `reservation_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '预约编号',
  `equipment_id` bigint NOT NULL COMMENT '设备ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `project_id` bigint NULL DEFAULT NULL COMMENT '关联课题ID',
  `reservation_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '预约类型：SELF_SERVICE自主使用,SAMPLE送样,ASSISTED辅助测试',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `purpose` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '使用目的',
  `sample_info` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '样品信息',
  `special_requirements` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '特殊要求',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'PENDING' COMMENT '预约状态：PENDING待审核,APPROVED已通过,REJECTED已拒绝,CANCELLED已取消,IN_PROGRESS进行中,COMPLETED已完成,OVERTIME超时,EARLY_FINISH提前结束',
  `approval_opinion` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审批意见',
  `approver_id` bigint NULL DEFAULT NULL COMMENT '审批人ID',
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `actual_start_time` datetime NULL DEFAULT NULL COMMENT '实际开始时间',
  `actual_end_time` datetime NULL DEFAULT NULL COMMENT '实际结束时间',
  `actual_duration` int NULL DEFAULT NULL COMMENT '实际使用时长（分钟）',
  `fee` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '费用',
  `is_paid` tinyint NULL DEFAULT 0 COMMENT '是否已支付：0否，1是',
  `is_late` tinyint NULL DEFAULT 0 COMMENT '是否迟到：0否，1是',
  `is_early_leave` tinyint NULL DEFAULT 0 COMMENT '是否早退：0否，1是',
  `is_overtime` tinyint NULL DEFAULT 0 COMMENT '是否超时：0否，1是',
  `is_reviewed` tinyint NULL DEFAULT 0 COMMENT '是否已评价：0否，1是',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `reservation_code`(`reservation_code` ASC) USING BTREE,
  INDEX `idx_equipment`(`equipment_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_start_time`(`start_time` ASC) USING BTREE,
  INDEX `idx_code`(`reservation_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '预约记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of reservation
-- ----------------------------
INSERT INTO `reservation` VALUES (1, 'RSV2024001', 1, 3, 2, 'SELF_SERVICE', '2024-06-15 09:00:00', '2024-06-15 11:00:00', '观察纳米材料的表面形貌', NULL, NULL, 'COMPLETED', NULL, 2, '2024-06-14 15:30:00', '2024-06-15 09:05:00', '2024-06-15 11:00:00', 115, 400.00, 0, 0, 0, 0, 1, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `reservation` VALUES (2, 'RSV2024002', 3, 4, 1, 'SAMPLE', '2024-06-16 14:00:00', '2024-06-16 16:00:00', '测试材料晶体结构', NULL, NULL, 'COMPLETED', NULL, 2, '2024-06-15 10:20:00', '2024-06-16 14:00:00', '2024-06-16 15:50:00', 110, 300.00, 0, 0, 0, 0, 1, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `reservation` VALUES (3, 'RSV2024003', 4, 5, 3, 'SELF_SERVICE', '2024-06-18 10:00:00', '2024-06-18 12:00:00', '蛋白质纯度检测', NULL, NULL, 'APPROVED', NULL, 2, '2024-06-17 16:00:00', NULL, NULL, NULL, 0.00, 0, 0, 0, 0, 0, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `reservation` VALUES (4, 'RSV2024004', 1, 6, NULL, 'SELF_SERVICE', '2024-06-20 13:00:00', '2024-06-20 15:00:00', '研究薄膜材料微观结构', NULL, NULL, 'REJECTED', 'aaa', 1, '2025-11-26 01:39:04', NULL, NULL, NULL, 400.00, 0, 0, 0, 0, 0, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `reservation` VALUES (5, 'RSV2024005', 10, 3, 2, 'SELF_SERVICE', '2024-06-22 09:00:00', '2024-06-22 11:00:00', '细胞共聚焦成像观察', NULL, NULL, 'APPROVED', NULL, 2, '2024-06-21 14:30:00', NULL, NULL, NULL, 0.00, 0, 0, 0, 0, 0, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `reservation` VALUES (6, 'RSV2024006', 8, 4, 1, 'SELF_SERVICE', '2024-06-25 14:00:00', '2024-06-25 16:00:00', '有机物红外光谱分析', NULL, NULL, 'REJECTED', NULL, 2, '2024-06-24 10:00:00', NULL, NULL, NULL, 0.00, 0, 0, 0, 0, 0, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `reservation` VALUES (7, 'RSV2024007', 12, 5, 3, 'SELF_SERVICE', '2024-06-17 10:00:00', '2024-06-17 11:00:00', '溶液浓度测定', NULL, NULL, 'COMPLETED', NULL, 2, '2024-06-16 15:00:00', '2024-06-17 10:00:00', '2024-06-17 10:58:00', 58, 0.00, 0, 0, 0, 0, 0, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `reservation` VALUES (8, 'R1764094828822', 2, 3, NULL, 'SELF_SERVICE', '2025-11-27 02:13:26', '2025-11-27 03:13:26', '', NULL, NULL, 'APPROVED', '通过', 1, '2025-11-26 02:20:42', NULL, NULL, NULL, 250.00, 0, 0, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO `reservation` VALUES (9, 'R1764095143937', 1, 3, NULL, 'SELF_SERVICE', '2025-11-27 02:25:31', '2025-11-27 02:27:31', 'wcnm', NULL, NULL, 'APPROVED', '通过', 1, '2025-11-26 13:33:56', NULL, NULL, NULL, 100.00, 0, 0, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO `reservation` VALUES (10, 'R1764135198401', 1, 3, NULL, 'SELF_SERVICE', '2025-11-27 14:33:08', '2025-11-27 15:33:08', '', NULL, NULL, 'APPROVED', '通过', 1, '2025-11-26 13:33:58', NULL, NULL, NULL, 200.00, 0, 0, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO `reservation` VALUES (11, 'R1764136819010', 2, 3, NULL, 'SELF_SERVICE', '2025-11-26 15:00:43', '2025-11-26 17:00:43', '', NULL, NULL, 'APPROVED', '通过', 1, '2025-11-26 14:00:40', NULL, NULL, NULL, 500.00, 0, 0, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO `reservation` VALUES (12, 'R1764136893572', 2, 3, NULL, 'SELF_SERVICE', '2025-11-26 17:00:02', '2025-11-26 19:20:02', '', NULL, NULL, 'APPROVED', '通过', 1, '2025-11-26 14:01:43', NULL, NULL, NULL, 582.50, 0, 0, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO `reservation` VALUES (13, 'R1764528188285', 2, 3, NULL, 'SELF_SERVICE', '2025-12-01 12:00:43', '2025-12-01 16:00:43', '', NULL, NULL, 'APPROVED', '通过', 1, '2025-12-01 02:43:34', NULL, NULL, NULL, 1000.00, 0, 0, 0, 0, 0, NULL, '2025-12-01 02:43:08', '2025-12-01 02:43:08');
INSERT INTO `reservation` VALUES (14, 'R1764528744143', 1, 3, NULL, 'SELF_SERVICE', '2025-12-01 03:00:00', '2025-12-01 11:00:00', '', NULL, NULL, 'PENDING', NULL, NULL, NULL, NULL, NULL, NULL, 1600.00, 0, 0, 0, 0, 0, NULL, '2025-12-01 02:52:24', '2025-12-01 02:52:24');
INSERT INTO `reservation` VALUES (15, 'R1764528776101', 1, 3, NULL, 'SELF_SERVICE', '2025-12-02 04:00:00', '2025-12-02 07:00:00', '', NULL, NULL, 'PENDING', NULL, NULL, NULL, NULL, NULL, NULL, 600.00, 0, 0, 0, 0, 0, NULL, '2025-12-01 02:52:56', '2025-12-01 02:52:56');
INSERT INTO `reservation` VALUES (16, 'R1764748885675', 2, 8, NULL, 'SELF_SERVICE', '2025-12-03 17:00:00', '2025-12-03 19:00:00', '玩', NULL, NULL, 'COMPLETED', '通过', 1, '2025-12-03 16:02:13', '2025-12-03 16:02:20', '2025-12-03 16:09:18', 6, 0.00, 0, 0, 1, 0, 0, NULL, '2025-12-03 16:01:26', '2025-12-03 16:01:26');
INSERT INTO `reservation` VALUES (17, 'R1764749008719', 2, 8, NULL, 'SELF_SERVICE', '2025-12-03 19:00:00', '2025-12-03 20:00:00', '玩', NULL, NULL, 'APPROVED', '通过', 1, '2025-12-03 16:03:52', NULL, NULL, NULL, 0.00, 0, 0, 0, 0, 0, NULL, '2025-12-03 16:03:29', '2025-12-03 16:03:29');

-- ----------------------------
-- Table structure for sys_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限名称',
  `permission_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限标识',
  `resource_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资源类型：MENU菜单,BUTTON按钮,API接口',
  `url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '资源路径',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父级ID',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '权限描述',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `permission_key`(`permission_key` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_permission
-- ----------------------------

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `role_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色标识',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色描述',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0禁用，1正常',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `role_key`(`role_key` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', 'SUPER_ADMIN', '拥有所有权限', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `sys_role` VALUES (2, '设备管理员', 'EQUIPMENT_ADMIN', '管理设备信息和预约', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `sys_role` VALUES (3, '普通用户', 'USER', '使用设备和预约', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `sys_role` VALUES (4, '审核员', 'AUDITOR', '审核预约申请', 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33');

-- ----------------------------
-- Table structure for sys_role_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_permission`(`role_id` ASC, `permission_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色权限关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_permission
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码（加密）',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '真实姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL',
  `identity_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '身份类型：TEACHER教师,STUDENT学生,RESEARCHER科研人员,EXTERNAL外部用户',
  `college` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属学院',
  `department` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '部门/专业',
  `student_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学号/工号',
  `research_field` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '研究方向',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0禁用，1正常',
  `is_verified` tinyint NULL DEFAULT 0 COMMENT '是否实名认证：0未认证，1已认证',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `last_login_time` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_phone`(`phone` ASC) USING BTREE,
  INDEX `idx_identity`(`identity_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$3EyqUalJVxkpbfdG8OsTM.K3jaZesSt3wQRCoKWVPChw8m4e8SPQ.', '系统管理员', '13800138000', 'admin@wzxy.edu.cn', NULL, 'TEACHER', NULL, NULL, NULL, NULL, 1, 1, '2025-11-25 22:42:33', '2025-11-27 01:10:51', '2025-12-03 14:39:05');
INSERT INTO `sys_user` VALUES (2, 'zhangsan', '$2a$10$3EyqUalJVxkpbfdG8OsTM.K3jaZesSt3wQRCoKWVPChw8m4e8SPQ.', '张三', '13800138001', 'zhangsan@wzxy.edu.cn', NULL, 'TEACHER', '机械工程学院', '机械设计系', 'T2024001', NULL, 1, 1, '2025-11-25 22:42:33', '2025-11-25 22:47:19', '2025-11-25 22:47:43');
INSERT INTO `sys_user` VALUES (3, 'lisi', '$2a$10$3EyqUalJVxkpbfdG8OsTM.K3jaZesSt3wQRCoKWVPChw8m4e8SPQ.', '李四i', '13800138002', 'lisi@wzxy.edu.cn', NULL, 'EXTERNAL', '电气工程学院', '电气工程专业', '2021001', NULL, 1, 1, '2025-11-25 22:42:33', '2025-11-25 22:47:21', '2025-12-03 15:29:11');
INSERT INTO `sys_user` VALUES (4, 'wangwu', '$2a$10$3EyqUalJVxkpbfdG8OsTM.K3jaZesSt3wQRCoKWVPChw8m4e8SPQ.', '王五', '13800138003', 'wangwu@wzxy.edu.cn', NULL, 'RESEARCHER', '化学化工学院', '分析化学研究室', 'R2024001', NULL, 1, 1, '2025-11-25 22:42:33', '2025-11-25 22:47:23', NULL);
INSERT INTO `sys_user` VALUES (5, 'zhaoliu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵六', '13800138004', 'zhaoliu@wzxy.edu.cn', NULL, 'STUDENT', '物理科学与工程技术学院', '应用物理专业', '2022001', NULL, 1, 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33', NULL);
INSERT INTO `sys_user` VALUES (6, 'sunqi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '孙七', '13800138005', 'sunqi@wzxy.edu.cn', NULL, 'TEACHER', '生命科学与技术学院', '生物工程系', 'T2024002', NULL, 1, 1, '2025-11-25 22:42:33', '2025-11-25 22:42:33', NULL);
INSERT INTO `sys_user` VALUES (8, 'pyq', '$2a$10$a5tHKtGl1l5wcaxkXYc4weVzu8hT2KWaWJD4SMXlbdy1HozXYtyPW', 'pyq', '15677410111', '', NULL, 'STUDENT', '机械工程学院', NULL, NULL, NULL, 1, 1, '2025-11-26 22:30:49', '2025-12-03 15:05:56', '2025-12-03 15:18:11');
INSERT INTO `sys_user` VALUES (9, 'pyq1', '$2a$10$a5tHKtGl1l5wcaxkXYc4weVzu8hT2KWaWJD4SMXlbdy1HozXYtyPW', 'pyq', '15677410862', '', NULL, 'EXTERNAL', NULL, NULL, NULL, NULL, 1, 0, '2025-11-26 22:40:01', '2025-12-03 14:38:43', NULL);
INSERT INTO `sys_user` VALUES (10, '1313', '$2a$10$a5tHKtGl1l5wcaxkXYc4weVzu8hT2KWaWJD4SMXlbdy1HozXYtyPW', '2132143', '111', '', NULL, 'EXTERNAL', NULL, NULL, NULL, NULL, 1, 0, '2025-12-03 14:38:23', '2025-12-03 14:38:23', NULL);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_role`(`user_id` ASC, `role_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1, 1, '2025-11-25 22:42:33');
INSERT INTO `sys_user_role` VALUES (2, 2, 2, '2025-11-25 22:42:33');
INSERT INTO `sys_user_role` VALUES (3, 3, 3, '2025-11-25 22:42:33');
INSERT INTO `sys_user_role` VALUES (4, 4, 3, '2025-11-25 22:42:33');
INSERT INTO `sys_user_role` VALUES (5, 5, 3, '2025-11-25 22:42:33');
INSERT INTO `sys_user_role` VALUES (6, 6, 3, '2025-11-25 22:42:33');
INSERT INTO `sys_user_role` VALUES (7, 7, 3, '2025-11-25 22:42:33');
INSERT INTO `sys_user_role` VALUES (8, 10, 3, '2025-12-03 14:38:23');

-- ----------------------------
-- Table structure for system_config
-- ----------------------------
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置键',
  `config_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置值',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '配置描述',
  `config_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'TEXT' COMMENT '配置类型：TEXT文本,NUMBER数字,BOOLEAN布尔,JSON对象',
  `is_system` tinyint NULL DEFAULT 0 COMMENT '是否系统配置：0否，1是',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `config_key`(`config_key` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of system_config
-- ----------------------------
INSERT INTO `system_config` VALUES (1, 'system.name', '梧州学院大型仪器设备共享平台', '系统名称', 'TEXT', 0, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `system_config` VALUES (2, 'system.version', '1.0.0', '系统版本', 'TEXT', 0, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `system_config` VALUES (3, 'reservation.advance_days', '7', '可提前预约天数', 'NUMBER', 0, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `system_config` VALUES (4, 'reservation.cancel_hours', '24', '可取消预约的提前小时数', 'NUMBER', 0, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `system_config` VALUES (5, 'reservation.late_minutes', '15', '迟到时间阈值（分钟）', 'NUMBER', 0, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `system_config` VALUES (6, 'reservation.overtime_minutes', '30', '超时时间阈值（分钟）', 'NUMBER', 0, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `system_config` VALUES (7, 'training.pass_score', '60', '培训及格分数', 'NUMBER', 0, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `system_config` VALUES (8, 'file.upload.max_size', '10485760', '文件上传最大大小（字节）', 'NUMBER', 0, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `system_config` VALUES (9, 'file.upload.allowed_types', 'jpg,jpeg,png,pdf,doc,docx,xls,xlsx,zip', '允许上传的文件类型', 'TEXT', 0, '2025-11-25 22:42:33', '2025-11-25 22:42:33');

-- ----------------------------
-- Table structure for system_log
-- ----------------------------
DROP TABLE IF EXISTS `system_log`;
CREATE TABLE `system_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '操作人ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作人用户名',
  `operation` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作类型',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '请求方法',
  `params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '请求参数',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'IP归属地',
  `browser` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '浏览器',
  `os` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作系统',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0失败，1成功',
  `error_msg` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '错误信息',
  `execute_time` int NULL DEFAULT NULL COMMENT '执行时间（毫秒）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of system_log
-- ----------------------------

-- ----------------------------
-- Table structure for training
-- ----------------------------
DROP TABLE IF EXISTS `training`;
CREATE TABLE `training`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '培训ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '培训标题',
  `level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '基础' COMMENT '培训级别：基础、中级、高级',
  `equipment_id` bigint NULL DEFAULT NULL COMMENT '关联设备ID（NULL表示通用培训）',
  `trainer` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '培训讲师',
  `training_date` date NOT NULL COMMENT '培训日期',
  `start_time` time NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` time NULL DEFAULT NULL COMMENT '结束时间',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '培训地点',
  `capacity` int NOT NULL COMMENT '容纳人数',
  `enrolled_count` int NULL DEFAULT 0 COMMENT '已报名人数',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '培训内容',
  `requirements` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '参加要求',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'UPCOMING' COMMENT '状态：UPCOMING待开始,ONGOING进行中,COMPLETED已完成,CANCELLED已取消',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '培训图片（JSON数组或单个URL）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_equipment`(`equipment_id` ASC) USING BTREE,
  INDEX `idx_date`(`training_date` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '培训课程表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of training
-- ----------------------------
INSERT INTO `training` VALUES (1, '扫描电子显微镜基础操作培训', '基础', 1, '张教授', '2025-12-05', '14:00:00', '17:00:00', '实验楼A301', 20, 18, '1.SEM工作原理\n2.样品制备要求\n3.基本操作流程\n4.图像采集与处理\n5.安全注意事项', NULL, 'UPCOMING', '/images/2025/11/26/2b2ebc48b7454f62a269549b60eaea7e.jpg', '2025-11-25 22:42:33', '2025-12-03 16:15:47');
INSERT INTO `training` VALUES (2, 'X射线衍射仪使用培训', '基础', 3, '王教授', '2024-07-10', '09:00:00', '12:00:00', '实验楼B201', 15, 11, '1.XRD基本原理\n2.样品制备\n3.仪器操作\n4.数据分析方法', NULL, 'COMPLETED', '/images/2025/11/27/1d9cb8ee46d84257a0f8861eb23d600d.jpg', '2025-11-25 22:42:33', '2025-12-03 16:16:07');
INSERT INTO `training` VALUES (3, '高效液相色谱仪操作培训', '基础', 4, '赵教授', '2024-06-10', '14:00:00', '17:00:00', '实验楼C101', 25, 25, '1.HPLC原理介绍\n2.色谱柱选择\n3.流动相配制\n4.操作规程\n5.数据分析', NULL, 'COMPLETED', NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `training` VALUES (4, '核磁共振波谱仪高级应用', '基础', 7, '郑教授', '2025-12-01', '09:00:00', '16:00:00', '实验楼D301', 11, 9, '1.多核NMR技术\n2.二维NMR实验\n3.复杂谱图解析\n4.定量分析方法', NULL, 'COMPLETED', '/images/2025/11/26/24727956321f450681382555340b44ee.jpg', '2025-11-25 22:42:33', '2025-12-03 16:16:00');
INSERT INTO `training` VALUES (5, '312412', '基础', NULL, '1241', '2025-12-18', '16:24:07', '18:24:07', '12414', 30, 2, '241412', NULL, 'UPCOMING', '/images/2025/12/03/c7ed8a887e5d44168756346eeabcfbc1.jpg', '2025-12-03 16:48:54', '2025-12-03 17:24:34');

-- ----------------------------
-- Table structure for training_enrollment
-- ----------------------------
DROP TABLE IF EXISTS `training_enrollment`;
CREATE TABLE `training_enrollment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '报名ID',
  `training_id` bigint NOT NULL COMMENT '培训ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'ENROLLED' COMMENT '状态：ENROLLED已报名,ATTENDED已参加,PASSED已通过,FAILED未通过,CANCELLED已取消',
  `attendance_time` datetime NULL DEFAULT NULL COMMENT '签到时间',
  `score` tinyint NULL DEFAULT NULL COMMENT '考核分数',
  `certificate_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '证书URL',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_training_user`(`training_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_training`(`training_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '培训报名表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of training_enrollment
-- ----------------------------
INSERT INTO `training_enrollment` VALUES (1, 1, 3, 'CANCELLED', NULL, NULL, NULL, NULL, '2025-11-25 22:42:33', '2025-12-03 16:36:05');
INSERT INTO `training_enrollment` VALUES (2, 1, 4, 'APPROVED', NULL, NULL, NULL, NULL, '2025-11-25 22:42:33', '2025-11-26 17:12:30');
INSERT INTO `training_enrollment` VALUES (3, 1, 5, 'ENROLLED', NULL, NULL, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `training_enrollment` VALUES (4, 2, 3, 'CANCELLED', NULL, NULL, NULL, NULL, '2025-11-25 22:42:33', '2025-11-26 17:03:13');
INSERT INTO `training_enrollment` VALUES (5, 2, 6, 'ENROLLED', NULL, NULL, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `training_enrollment` VALUES (6, 3, 3, 'PASSED', '2024-06-10 14:00:00', 95, '/certificates/2024/cert_user3_training3.pdf', NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `training_enrollment` VALUES (7, 3, 4, 'PASSED', '2024-06-10 14:05:00', 88, '/certificates/2024/cert_user4_training3.pdf', NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `training_enrollment` VALUES (8, 3, 5, 'ATTENDED', '2024-06-10 14:10:00', 55, NULL, NULL, '2025-11-25 22:42:33', '2025-11-25 22:42:33');
INSERT INTO `training_enrollment` VALUES (9, 4, 3, 'APPROVED_LEAVE', NULL, NULL, NULL, '1111', NULL, '2025-11-26 17:19:47');
INSERT INTO `training_enrollment` VALUES (14, 1, 8, 'APPROVED', NULL, NULL, NULL, NULL, '2025-12-03 16:17:50', '2025-12-03 16:25:31');
INSERT INTO `training_enrollment` VALUES (18, 5, 8, 'APPROVED', NULL, NULL, NULL, NULL, '2025-12-03 16:49:43', '2025-12-03 16:50:14');
INSERT INTO `training_enrollment` VALUES (19, 5, 3, 'APPROVED', NULL, NULL, NULL, NULL, '2025-12-03 16:49:55', '2025-12-03 17:19:28');

SET FOREIGN_KEY_CHECKS = 1;
