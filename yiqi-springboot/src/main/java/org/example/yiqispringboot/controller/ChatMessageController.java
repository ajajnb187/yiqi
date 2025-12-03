package org.example.yiqispringboot.controller;

import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.ChatMessage;
import org.example.yiqispringboot.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 聊天消息控制器
 */
@RestController
@RequestMapping("/chat")
public class ChatMessageController {
    
    @Autowired
    private ChatMessageService chatMessageService;
    
    /**
     * 获取用户的会话列表
     */
    @GetMapping("/sessions/user/{userId}")
    public Result<List<Map<String, Object>>> getUserSessions(@PathVariable Long userId) {
        List<Map<String, Object>> sessions = chatMessageService.getUserSessions(userId);
        return Result.success(sessions);
    }
    
    /**
     * 获取管理员的会话列表
     */
    @GetMapping("/sessions/admin")
    public Result<List<Map<String, Object>>> getAdminSessions() {
        List<Map<String, Object>> sessions = chatMessageService.getAdminSessions();
        return Result.success(sessions);
    }
    
    /**
     * 获取会话的历史消息
     */
    @GetMapping("/messages/{sessionId}")
    public Result<List<ChatMessage>> getSessionMessages(
            @PathVariable String sessionId,
            @RequestParam(defaultValue = "50") Integer limit) {
        List<ChatMessage> messages = chatMessageService.getSessionMessages(sessionId, limit);
        return Result.success(messages);
    }
    
    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread/{userId}")
    public Result<Integer> getUnreadCount(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "USER") String userType) {
        Integer count = chatMessageService.getUnreadCount(userId, userType);
        return Result.success(count);
    }
    
    /**
     * 标记会话消息为已读
     */
    @PostMapping("/read/{sessionId}")
    public Result<Void> markAsRead(
            @PathVariable String sessionId,
            @RequestParam Long userId) {
        chatMessageService.markAsRead(sessionId, userId);
        return Result.success();
    }
    
    /**
     * 获取会话最新消息
     */
    @GetMapping("/latest/{sessionId}")
    public Result<ChatMessage> getLatestMessage(@PathVariable String sessionId) {
        ChatMessage message = chatMessageService.getLatestMessage(sessionId);
        return Result.success(message);
    }
}
