package org.example.yiqispringboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.yiqispringboot.entity.ChatMessage;
import org.example.yiqispringboot.entity.Equipment;
import org.example.yiqispringboot.entity.User;
import org.example.yiqispringboot.mapper.ChatMessageMapper;
import org.example.yiqispringboot.mapper.EquipmentMapper;
import org.example.yiqispringboot.mapper.UserMapper;
import org.example.yiqispringboot.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 聊天消息服务实现
 */
@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {
    
    @Autowired
    private EquipmentMapper equipmentMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public List<Map<String, Object>> getUserSessions(Long userId) {
        // 查询用户参与的所有会话
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSenderId, userId)
                .or()
                .eq(ChatMessage::getReceiverId, userId);
        wrapper.orderByDesc(ChatMessage::getCreateTime);
        
        List<ChatMessage> messages = this.list(wrapper);
        
        // 按sessionId分组
        Map<String, List<ChatMessage>> sessionMap = messages.stream()
                .collect(Collectors.groupingBy(ChatMessage::getSessionId));
        
        // 构建会话列表
        List<Map<String, Object>> sessions = new ArrayList<>();
        for (Map.Entry<String, List<ChatMessage>> entry : sessionMap.entrySet()) {
            String sessionId = entry.getKey();
            List<ChatMessage> msgs = entry.getValue();
            
            if (msgs.isEmpty()) continue;
            
            ChatMessage latestMsg = msgs.get(0);
            Long equipmentId = latestMsg.getEquipmentId();
            
            // 获取设备信息
            Equipment equipment = equipmentMapper.selectById(equipmentId);
            
            // 统计未读消息
            long unreadCount = msgs.stream()
                    .filter(m -> !m.getIsRead() && !m.getSenderId().equals(userId))
                    .count();
            
            // 从sessionId中提取userId
            String[] parts = sessionId.split("_");
            Long sessionUserId = parts.length > 1 ? Long.parseLong(parts[1]) : userId;
            
            Map<String, Object> session = new HashMap<>();
            session.put("sessionId", sessionId);
            session.put("equipmentId", equipmentId);
            session.put("userId", sessionUserId);
            session.put("equipmentName", equipment != null ? equipment.getEquipmentName() : "未知设备");
            session.put("equipmentImage", equipment != null ? equipment.getImages() : null);
            session.put("lastMessage", latestMsg.getContent());
            session.put("lastMessageTime", latestMsg.getCreateTime());
            session.put("unreadCount", unreadCount);
            session.put("senderType", latestMsg.getSenderType());
            
            sessions.add(session);
        }
        
        // 按最后消息时间排序
        sessions.sort((a, b) -> {
            LocalDateTime timeA = (LocalDateTime) a.get("lastMessageTime");
            LocalDateTime timeB = (LocalDateTime) b.get("lastMessageTime");
            return timeB.compareTo(timeA);
        });
        
        return sessions;
    }
    
    @Override
    public List<Map<String, Object>> getAdminSessions() {
        // 查询所有会话
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ChatMessage::getCreateTime);
        
        List<ChatMessage> messages = this.list(wrapper);
        
        // 按sessionId分组
        Map<String, List<ChatMessage>> sessionMap = messages.stream()
                .collect(Collectors.groupingBy(ChatMessage::getSessionId));
        
        // 构建会话列表
        List<Map<String, Object>> sessions = new ArrayList<>();
        for (Map.Entry<String, List<ChatMessage>> entry : sessionMap.entrySet()) {
            String sessionId = entry.getKey();
            List<ChatMessage> msgs = entry.getValue();
            
            if (msgs.isEmpty()) continue;
            
            ChatMessage latestMsg = msgs.get(0);
            Long equipmentId = latestMsg.getEquipmentId();
            
            // 从sessionId中提取userId
            String[] parts = sessionId.split("_");
            Long userId = parts.length > 1 ? Long.parseLong(parts[1]) : null;
            
            // 获取设备和用户信息
            Equipment equipment = equipmentMapper.selectById(equipmentId);
            User user = userId != null ? userMapper.selectById(userId) : null;
            
            // 统计未读消息（管理员未读的消息）
            long unreadCount = msgs.stream()
                    .filter(m -> !m.getIsRead() && "USER".equals(m.getSenderType()))
                    .count();
            
            Map<String, Object> session = new HashMap<>();
            session.put("sessionId", sessionId);
            session.put("equipmentId", equipmentId);
            session.put("userId", userId);
            session.put("userName", user != null ? user.getUsername() : "未知用户");
            session.put("userRealName", user != null ? user.getRealName() : "");
            session.put("equipmentName", equipment != null ? equipment.getEquipmentName() : "未知设备");
            session.put("equipmentImage", equipment != null ? equipment.getImages() : null);
            session.put("lastMessage", latestMsg.getContent());
            session.put("lastMessageTime", latestMsg.getCreateTime());
            session.put("unreadCount", unreadCount);
            
            sessions.add(session);
        }
        
        // 按最后消息时间排序
        sessions.sort((a, b) -> {
            LocalDateTime timeA = (LocalDateTime) a.get("lastMessageTime");
            LocalDateTime timeB = (LocalDateTime) b.get("lastMessageTime");
            return timeB.compareTo(timeA);
        });
        
        return sessions;
    }
    
    @Override
    public List<ChatMessage> getSessionMessages(String sessionId, Integer limit) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId);
        wrapper.orderByDesc(ChatMessage::getCreateTime);
        
        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }
        
        List<ChatMessage> messages = this.list(wrapper);
        // 倒序排列（从旧到新）
        Collections.reverse(messages);
        return messages;
    }
    
    @Override
    public Integer getUnreadCount(Long userId, String userType) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getIsRead, false);
        
        if ("ADMIN".equals(userType)) {
            // 管理员：统计用户发送的未读消息
            wrapper.eq(ChatMessage::getSenderType, "USER");
        } else {
            // 普通用户：统计管理员发送给自己的未读消息
            wrapper.eq(ChatMessage::getReceiverId, userId);
            wrapper.eq(ChatMessage::getSenderType, "ADMIN");
        }
        
        return Math.toIntExact(this.count(wrapper));
    }
    
    @Override
    public void markAsRead(String sessionId, Long userId) {
        LambdaUpdateWrapper<ChatMessage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId);
        wrapper.ne(ChatMessage::getSenderId, userId); // 不是自己发送的
        wrapper.eq(ChatMessage::getIsRead, false);
        wrapper.set(ChatMessage::getIsRead, true);
        
        this.update(wrapper);
    }
    
    @Override
    public ChatMessage getLatestMessage(String sessionId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId);
        wrapper.orderByDesc(ChatMessage::getCreateTime);
        wrapper.last("LIMIT 1");
        
        return this.getOne(wrapper);
    }
}
