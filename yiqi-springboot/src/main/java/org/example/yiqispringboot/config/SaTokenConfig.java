package org.example.yiqispringboot.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;

/**
 * Sa-Token 配置类
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {
    
    /**
     * 注册 Sa-Token 拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 拦截器，打开注解式鉴权功能
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 登录校验 -- 拦截所有路由，并排除登录接口
            SaRouter.match("/**")
                .notMatch("/user/login")           // 登录接口
                .notMatch("/user/register")        // 注册接口
                .notMatch("/file/upload")          // 文件上传
                .notMatch("/images/**")            // 静态图片资源
                .notMatch("/equipment/page")       // 设备列表（公开访问）
                .notMatch("/equipment/{id}")       // 设备详情（公开访问）
                .notMatch("/equipment/category/**") // 设备分类（公开访问）
                .notMatch("/druid/**")             // Druid监控
                .notMatch("/error")                // 错误页面
                .check(() -> StpUtil.checkLogin());
        })).addPathPatterns("/**");
    }
    
    /**
     * 配置静态资源映射（已改用ImageController接口方式访问图片）
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 静态资源映射已由 ImageController 接口替代
        // 保留此方法以防后续需要其他静态资源配置
    }
}
