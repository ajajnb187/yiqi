package org.example.yiqispringboot.service;

import org.example.yiqispringboot.entity.User;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 用户Service
 */
public interface UserService extends IService<User> {
    
    /**
     * 用户注册
     */
    User register(User user);
    
    /**
     * 用户登录
     */
    User login(String username, String password);
    
    /**
     * 根据用户名查询用户
     */
    User getUserByUsername(String username);
    
    /**
     * 修改密码
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);
    
    /**
     * 分页查询用户（管理员）
     */
    Page<User> getUserPage(Integer current, Integer size, String keyword, 
                           String identityType, String college, Boolean isVerified);
    
    /**
     * 创建用户（管理员）
     */
    User createUser(User user);
    
    /**
     * 更新用户信息（管理员）
     */
    boolean updateUserInfo(User user);
    
    /**
     * 认证用户（管理员）
     */
    boolean certifyUser(Long userId);
}






