package org.example.yiqispringboot.websocket;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.example.yiqispringboot.entity.ChatMessage;
import org.example.yiqispringboot.mapper.ChatMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

/**
 * WebSocket聊天服务端点
 * ws://localhost:9090/ws/chat/{equipmentId}/{userId}/{userType}
 */
@Slf4j
@Component
@ServerEndpoint("/ws/chat/{equipmentId}/{userId}/{userType}")
public class ChatWebSocket {
    
    // 静态变量，用来记录当前在线连接数
    private static int onlineCount = 0;
    
    // concurrent包的线程安全Set，用来存放每个客户端对应的WebSocket对象
    private static Map<String, ChatWebSocket> webSocketMap = new ConcurrentHashMap<>();
    
    // 与某个客户端的连接会话，需要通过它来给客户端发送数据
    private Session session;
    
    // 用户标识
    private String userId;
    
    // 设备ID
    private String equipmentId;
    
    // 用户类型：USER或ADMIN
    private String userType;
    
    // 注入Mapper需要使用静态注入
    private static ChatMessageMapper chatMessageMapper;
    
    @Autowired
    public void setChatMessageMapper(ChatMessageMapper chatMessageMapper) {
        ChatWebSocket.chatMessageMapper = chatMessageMapper;
    }
    
    private static ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("equipmentId") String equipmentId,
                       @PathParam("userId") String userId, @PathParam("userType") String userType) {
        this.session = session;
        this.userId = userId;
        this.equipmentId = equipmentId;
        this.userType = userType;
        
        String key = equipmentId + "_" + userId + "_" + userType;
        webSocketMap.put(key, this);
        
        addOnlineCount();
        log.info("用户连接:{}, 设备:{}, 类型:{}, 当前在线人数为:{}", userId, equipmentId, userType, getOnlineCount());
        
        // 发送欢迎消息
        try {
            sendMessage("{\"type\":\"connect\",\"message\":\"连接成功\"}");
        } catch (IOException e) {
            log.error("用户:{}, 网络异常!!!!!!", userId);
        }
    }
    
    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose() {
        String key = equipmentId + "_" + userId + "_" + userType;
        webSocketMap.remove(key);
        subOnlineCount();
        log.info("用户退出:{}, 设备:{}, 当前在线人数为:{}", userId, equipmentId, getOnlineCount());
    }
    
    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("用户消息:{}, 设备:{}, 报文:{}", userId, equipmentId, message);
        
        try {
            // 解析消息
            @SuppressWarnings("unchecked")
            Map<String, Object> msgMap = objectMapper.readValue(message, Map.class);
            
            String content = (String) msgMap.get("content");
            String msgType = (String) msgMap.get("messageType");
            
            // 保存消息到数据库
            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setSessionId(equipmentId + "_" + userId);
            chatMessage.setEquipmentId(Long.parseLong(equipmentId));
            chatMessage.setSenderId(Long.parseLong(userId));
            chatMessage.setSenderType(userType);
            chatMessage.setContent(content);
            chatMessage.setMessageType(msgType != null ? msgType : "TEXT");
            chatMessage.setIsRead(false);
            chatMessage.setCreateTime(LocalDateTime.now());
            
            if (chatMessageMapper != null) {
                chatMessageMapper.insert(chatMessage);
            }
            
            // 转发消息
            String receiverType = "USER".equals(userType) ? "ADMIN" : "USER";
            sendToUser(equipmentId, receiverType, message);
            
        } catch (Exception e) {
            log.error("消息处理异常:", e);
        }
    }
    
    /**
     * 发生错误时调用
     */
    @OnError
    public void onError(Session session, Throwable error) {
        log.error("用户错误:{}, 设备:{}, 原因:{}", userId, equipmentId, error.getMessage());
        error.printStackTrace();
    }
    
    /**
     * 实现服务器主动推送
     */
    public void sendMessage(String message) throws IOException {
        this.session.getBasicRemote().sendText(message);
    }
    
    /**
     * 发送消息给特定用户
     */
    public static void sendToUser(String equipmentId, String userType, String message) {
        webSocketMap.forEach((key, ws) -> {
            if (key.startsWith(equipmentId) && key.endsWith(userType)) {
                try {
                    ws.sendMessage(message);
                } catch (IOException e) {
                    log.error("发送消息异常:", e);
                }
            }
        });
    }
    
    public static synchronized int getOnlineCount() {
        return onlineCount;
    }
    
    public static synchronized void addOnlineCount() {
        ChatWebSocket.onlineCount++;
    }
    
    public static synchronized void subOnlineCount() {
        ChatWebSocket.onlineCount--;
    }
}
