package org.example.yiqispringboot.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.User;
import org.example.yiqispringboot.mapper.RoleMapper;
import org.example.yiqispringboot.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户Controller
 */
@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private RoleMapper roleMapper;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        try {
            User result = userService.register(user);
            return Result.success("注册成功", result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 用户登录（集成Sa-Token）
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestParam String username, @RequestParam String password) {
        try {
            // 验证用户名密码
            User user = userService.login(username, password);
            
            // 使用Sa-Token进行登录，传入用户ID
            StpUtil.login(user.getId());
            
            // 获取Token
            String token = StpUtil.getTokenValue();
            
            // 查询用户角色
            List<String> roles = roleMapper.selectRoleKeysByUserId(user.getId());
            
            // 设置用户角色信息（用于前端判断）
            if (roles != null && !roles.isEmpty()) {
                // 如果有SUPER_ADMIN或EQUIPMENT_ADMIN角色，设置为admin
                if (roles.contains("SUPER_ADMIN") || roles.contains("EQUIPMENT_ADMIN")) {
                    user.setRole("admin");
                } else {
                    user.setRole("user");
                }
            } else {
                user.setRole("user");
            }
            
            // 返回token、用户信息和角色列表
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("user", user);
            result.put("roles", roles);
            
            return Result.success("登录成功", result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        StpUtil.logout();
        return Result.success("登出成功");
    }
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/info/{id}")
    public Result<User> getUserInfo(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public Result<String> updateUser(@RequestBody User user) {
        boolean success = userService.updateById(user);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 修改密码
     */
    @PutMapping("/changePassword")
    public Result<String> changePassword(@RequestParam Long userId,
                                         @RequestParam String oldPassword,
                                         @RequestParam String newPassword) {
        try {
            boolean success = userService.changePassword(userId, oldPassword, newPassword);
            return success ? Result.success("密码修改成功") : Result.error("密码修改失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 分页查询用户（管理员）
     */
    @SaCheckRole(value = {"SUPER_ADMIN", "EQUIPMENT_ADMIN"}, mode = SaMode.OR)
    @GetMapping("/page")
    public Result<Page<User>> getUserPage(@RequestParam(defaultValue = "1") Integer current,
                                          @RequestParam(defaultValue = "10") Integer size,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) String identityType,
                                          @RequestParam(required = false) String college,
                                          @RequestParam(required = false) Boolean isVerified) {
        Page<User> page = userService.getUserPage(current, size, keyword, identityType, college, isVerified);
        // 清除密码字段
        page.getRecords().forEach(user -> user.setPassword(null));
        return Result.success(page);
    }
    
    /**
     * 创建用户（管理员）
     */
    @SaCheckRole(value = {"SUPER_ADMIN", "EQUIPMENT_ADMIN"}, mode = SaMode.OR)
    @PostMapping
    public Result<User> createUser(@RequestBody User user) {
        try {
            User result = userService.createUser(user);
            result.setPassword(null);
            return Result.success("创建成功", result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新用户信息（管理员）
     */
    @SaCheckRole(value = {"SUPER_ADMIN", "EQUIPMENT_ADMIN"}, mode = SaMode.OR)
    @PutMapping("/info")
    public Result<String> updateUserInfo(@RequestBody User user) {
        try {
            System.out.println("=== 更新用户信息 ===");
            System.out.println("用户ID: " + user.getId());
            System.out.println("用户名: " + user.getUsername());
            System.out.println("身份类型: " + user.getIdentityType());
            System.out.println("认证状态: " + user.getIsVerified());
            System.out.println("==================");
            
            boolean success = userService.updateUserInfo(user);
            return success ? Result.success("更新成功") : Result.error("更新失败");
        } catch (Exception e) {
            System.err.println("更新用户失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除用户（管理员）
     */
    @SaCheckRole(value = {"SUPER_ADMIN", "EQUIPMENT_ADMIN"}, mode = SaMode.OR)
    @DeleteMapping("/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        try {
            boolean success = userService.removeById(id);
            return success ? Result.success("删除成功") : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 认证用户（管理员）
     */
    @SaCheckRole(value = {"SUPER_ADMIN", "EQUIPMENT_ADMIN"}, mode = SaMode.OR)
    @PutMapping("/certify/{id}")
    public Result<String> certifyUser(@PathVariable Long id) {
        try {
            boolean success = userService.certifyUser(id);
            return success ? Result.success("认证成功") : Result.error("认证失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}




