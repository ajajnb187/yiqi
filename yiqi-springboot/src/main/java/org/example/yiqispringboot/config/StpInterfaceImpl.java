package org.example.yiqispringboot.config;

import cn.dev33.satoken.stp.StpInterface;
import org.example.yiqispringboot.mapper.RoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Sa-Token 权限认证接口实现
 */
@Component
public class StpInterfaceImpl implements StpInterface {
    
    @Autowired
    private RoleMapper roleMapper;
    
    /**
     * 返回指定用户拥有的角色标识集合
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        // 从数据库查询用户角色
        List<String> roles = roleMapper.selectRoleKeysByUserId(Long.parseLong(loginId.toString()));
        return roles != null ? roles : new ArrayList<>();
    }
    
    /**
     * 返回指定用户拥有的权限标识集合
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 暂时返回空列表，后续可以扩展权限功能
        return new ArrayList<>();
    }
}
