-- 创建聊天消息表
CREATE TABLE IF NOT EXISTS `chat_message` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `session_id` VARCHAR(100) NOT NULL COMMENT '会话ID（格式：equipmentId_userId）',
  `equipment_id` BIGINT(20) NOT NULL COMMENT '设备ID',
  `sender_id` BIGINT(20) NOT NULL COMMENT '发送者ID',
  `receiver_id` BIGINT(20) DEFAULT NULL COMMENT '接收者ID',
  `sender_type` VARCHAR(20) NOT NULL COMMENT '发送者类型：USER/ADMIN',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `message_type` VARCHAR(20) NOT NULL DEFAULT 'TEXT' COMMENT '消息类型',
  `is_read` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读：0未读，1已读',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_session_id` (`session_id`),
  INDEX `idx_equipment_id` (`equipment_id`),
  INDEX `idx_sender_id` (`sender_id`),
  INDEX `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';
