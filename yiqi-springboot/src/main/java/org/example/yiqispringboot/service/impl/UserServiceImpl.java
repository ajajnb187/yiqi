package org.example.yiqispringboot.service.impl;

import java.time.LocalDateTime;

import org.example.yiqispringboot.entity.Role;
import org.example.yiqispringboot.entity.User;
import org.example.yiqispringboot.entity.UserRole;
import org.example.yiqispringboot.mapper.RoleMapper;
import org.example.yiqispringboot.mapper.UserMapper;
import org.example.yiqispringboot.mapper.UserRoleMapper;
import org.example.yiqispringboot.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;

/**
 * 用户Service实现
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private UserRoleMapper userRoleMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(User user) {
        // 检查用户名是否已存在
        User existUser = getUserByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 校验手机号格式：可以为null，但不为空时必须符合格式
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            if (!user.getPhone().matches("^1[3-9]\\d{9}$")) {
                throw new RuntimeException("手机号格式不正确");
            }
            
            // 检查手机号是否已存在
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getPhone, user.getPhone());
            if (this.count(wrapper) > 0) {
                throw new RuntimeException("手机号已被注册");
            }
        } else {
            // 空字符串转为null
            user.setPhone(null);
        }
        
        // 加密密码
        String encryptedPassword = BCrypt.hashpw(user.getPassword());
        user.setPassword(encryptedPassword);
        
        // 设置默认值
        user.setStatus(1);
        user.setIsVerified(0);
        
        // 保存用户
        this.save(user);
        
        // 分配默认角色（普通用户）
        assignDefaultRole(user.getId());
        
        return user;
    }
    
    /**
     * 为新注册用户分配默认角色
     * 根据identityType分配不同角色：
     * - TEACHER/STUDENT/RESEARCHER: INTERNAL_USER（校内用户）
     * - EXTERNAL: EXTERNAL_USER（校外用户）
     */
    private void assignDefaultRole(Long userId) {
        try {
            User user = this.getById(userId);
            String roleKey;
            
            // 根据身份类型决定默认角色
            if (user.getIdentityType() != null && 
                ("TEACHER".equals(user.getIdentityType()) || 
                 "STUDENT".equals(user.getIdentityType()) || 
                 "RESEARCHER".equals(user.getIdentityType()))) {
                roleKey = "INTERNAL_USER";  // 校内用户
            } else {
                roleKey = "EXTERNAL_USER";  // 校外用户（默认）
            }
            
            // 查询角色
            LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
            roleWrapper.eq(Role::getRoleKey, roleKey);
            roleWrapper.eq(Role::getStatus, 1);
            Role role = roleMapper.selectOne(roleWrapper);
            
            if (role == null) {
                // 如果找不到指定角色，尝试查找通用的USER角色
                roleWrapper.clear();
                roleWrapper.eq(Role::getRoleKey, "USER");
                roleWrapper.eq(Role::getStatus, 1);
                role = roleMapper.selectOne(roleWrapper);
            }
            
            if (role != null) {
                // 创建用户角色关联
                UserRole userRole = new UserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(role.getId());
                userRole.setCreateTime(LocalDateTime.now());
                userRoleMapper.insert(userRole);
                
                System.out.println("=== 用户注册 ===");
                System.out.println("用户ID: " + userId);
                System.out.println("分配角色: " + role.getRoleName() + " (" + role.getRoleKey() + ")");
                System.out.println("===============");
            } else {
                System.err.println("警告：未找到默认角色，用户ID: " + userId);
            }
        } catch (Exception e) {
            System.err.println("分配默认角色失败: " + e.getMessage());
            e.printStackTrace();
            // 不抛出异常，避免影响用户注册
        }
    }
    
    @Override
    public User login(String username, String password) {
        // 查询用户
        User user = getUserByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证密码
        if (!BCrypt.checkpw(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        
        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        this.updateById(user);
        
        // 查询用户角色
        String roleKey = userRoleMapper.getRoleKeyByUserId(user.getId());
        System.out.println("=== 登录调试 ===");
        System.out.println("用户ID: " + user.getId());
        System.out.println("查询到的角色Key: " + roleKey);
        
        if (roleKey != null) {
            // 将角色key转换为简单的角色标识
            if (roleKey.contains("ADMIN")) {
                user.setRole("admin");
                System.out.println("设置角色为: admin");
            } else {
                user.setRole("user");
                System.out.println("设置角色为: user");
            }
        } else {
            user.setRole("user"); // 默认为普通用户
            System.out.println("未找到角色，默认设置为: user");
        }
        System.out.println("最终User对象的role: " + user.getRole());
        System.out.println("===============");
        
        // 清除密码
        user.setPassword(null);
        
        return user;
    }
    
    @Override
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return this.getOne(wrapper);
    }
    
    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        // 查询用户
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        
        // 加密新密码
        String encryptedPassword = BCrypt.hashpw(newPassword);
        user.setPassword(encryptedPassword);
        
        return this.updateById(user);
    }
    
    @Override
    public Page<User> getUserPage(Integer current, Integer size, String keyword,
                                  String identityType, String college, Boolean isVerified) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索（用户名、真实姓名、手机号）
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w
                .like(User::getUsername, keyword)
                .or().like(User::getRealName, keyword)
                .or().like(User::getPhone, keyword)
            );
        }
        
        // 身份类型筛选
        if (StrUtil.isNotBlank(identityType)) {
            wrapper.eq(User::getIdentityType, identityType);
        }
        
        // 学院筛选
        if (StrUtil.isNotBlank(college)) {
            wrapper.eq(User::getCollege, college);
        }
        
        // 认证状态筛选
        if (isVerified != null) {
            wrapper.eq(User::getIsVerified, isVerified ? 1 : 0);
        }
        
        // 按创建时间降序排列
        wrapper.orderByDesc(User::getCreateTime);
        
        return this.page(page, wrapper);
    }
    
    @Override
    public User createUser(User user) {
        // 检查用户名是否已存在
        User existUser = getUserByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 校验手机号格式：可以为null，但不为空时必须符合格式
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            if (!user.getPhone().matches("^1[3-9]\\d{9}$")) {
                throw new RuntimeException("手机号格式不正确");
            }
            
            // 检查手机号是否已存在
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getPhone, user.getPhone());
            if (this.count(wrapper) > 0) {
                throw new RuntimeException("手机号已被注册");
            }
        } else {
            // 空字符串转为null
            user.setPhone(null);
        }
        
        // 设置默认密码（如果没有提供）
        if (StrUtil.isBlank(user.getPassword())) {
            user.setPassword("123456");
        }
        
        // 加密密码
        String encryptedPassword = BCrypt.hashpw(user.getPassword());
        user.setPassword(encryptedPassword);
        
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getIsVerified() == null) {
            user.setIsVerified(0);
        }
        // isVerified在register方法中已经设置，这里不需要重复设置
        
        // 保存用户
        this.save(user);
        
        return user;
    }
    
    @Override
    public boolean updateUserInfo(User user) {
        if (user.getId() == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        
        User existUser = this.getById(user.getId());
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 如果修改了用户名，检查新用户名是否已存在
        if (StrUtil.isNotBlank(user.getUsername()) && !user.getUsername().equals(existUser.getUsername())) {
            User userByUsername = getUserByUsername(user.getUsername());
            if (userByUsername != null) {
                throw new RuntimeException("用户名已存在");
            }
        }
        
        // 校验手机号格式：可以为null，但不为空时必须符合格式
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            if (!user.getPhone().matches("^1[3-9]\\d{9}$")) {
                throw new RuntimeException("手机号格式不正确");
            }
            
            // 如果修改了手机号，检查新手机号是否已存在
            if (!user.getPhone().equals(existUser.getPhone())) {
                LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(User::getPhone, user.getPhone());
                wrapper.ne(User::getId, user.getId());
                if (this.count(wrapper) > 0) {
                    throw new RuntimeException("手机号已被使用");
                }
            }
        } else {
            // 空字符串转为null
            user.setPhone(null);
        }
        
        // 不允许通过此接口修改密码
        user.setPassword(null);
        
        return this.updateById(user);
    }
    
    @Override
    public boolean certifyUser(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setIsVerified(1);
        return this.updateById(user);
    }
}
