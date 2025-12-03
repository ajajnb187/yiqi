package org.example.yiqispringboot.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置
 * 图片上传到前端public目录，不需要后端映射
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    // 图片直接通过前端访问，无需配置
}
