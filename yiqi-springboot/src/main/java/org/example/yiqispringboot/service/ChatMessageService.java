package org.example.yiqispringboot.service;

import org.example.yiqispringboot.entity.ChatMessage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 聊天消息服务接口
 */
public interface ChatMessageService extends IService<ChatMessage> {
    
    /**
     * 获取用户的所有会话列表
     * @param userId 用户ID
     * @return 会话列表
     */
    List<Map<String, Object>> getUserSessions(Long userId);
    
    /**
     * 获取管理员的所有会话列表
     * @return 会话列表
     */
    List<Map<String, Object>> getAdminSessions();
    
    /**
     * 获取会话的历史消息
     * @param sessionId 会话ID
     * @param limit 限制数量
     * @return 消息列表
     */
    List<ChatMessage> getSessionMessages(String sessionId, Integer limit);
    
    /**
     * 获取未读消息数量
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 未读数量
     */
    Integer getUnreadCount(Long userId, String userType);
    
    /**
     * 标记会话消息为已读
     * @param sessionId 会话ID
     * @param userId 用户ID
     */
    void markAsRead(String sessionId, Long userId);
    
    /**
     * 获取会话最新消息
     * @param sessionId 会话ID
     * @return 最新消息
     */
    ChatMessage getLatestMessage(String sessionId);
}
