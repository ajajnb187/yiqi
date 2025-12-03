package org.example.yiqispringboot.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * WebSocket配置类
 * 用于支持Jakarta WebSocket (JSR-356)
 */
@Configuration
public class WebSocketConfig {
    
    /**
     * 注入ServerEndpointExporter
     * 这个Bean会自动注册使用@ServerEndpoint注解声明的WebSocket endpoint
     * 只在Web应用环境中创建，测试环境中不加载
     */
    @Bean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}
