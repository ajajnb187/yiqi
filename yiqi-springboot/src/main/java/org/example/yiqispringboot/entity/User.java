package org.example.yiqispringboot.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * 用户实体
 */
@Data
@TableName("sys_user")
public class User implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 用户ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码（加密）
     */
    private String password;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 身份类型（分层设计）：
     * 
     * 校内用户（享受校内价格）：
     * - TEACHER          教师
     * - STUDENT          学生
     * - RESEARCHER       科研人员
     * - POSTDOC          博士后
     * - ADMIN            管理员
     * 
     * 校外用户（校外价格）：
     * - EXTERNAL         校外用户（企业、其他高校等）
     */
    private String identityType;
    
    /**
     * 判断是否为校内用户
     * @return true-校内用户，false-校外用户
     */
    public boolean isInternalUser() {
        return identityType != null && !identityType.equals("EXTERNAL");
    }
    
    /**
     * 获取用户类别（用于收费标准判断）
     * @return INTERNAL-校内，EXTERNAL-校外
     */
    public String getUserCategory() {
        return isInternalUser() ? "INTERNAL" : "EXTERNAL";
    }
    
    /**
     * 所属学院
     */
    private String college;
    
    /**
     * 部门/专业
     */
    private String department;
    
    /**
     * 学号/工号
     */
    private String studentId;
    
    /**
     * 研究方向
     */
    private String researchField;
    
    /**
     * 状态：0禁用，1正常
     */
    private Integer status;
    
    /**
     * 是否实名认证：0未认证，1已认证
     */
    private Integer isVerified;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
    
    /**
     * 用户角色（不映射到数据库，用于前端判断）
     */
    @TableField(exist = false)
    private String role;
}
