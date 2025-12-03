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
 * 咨询记录实体
 */
@Data
@TableName("consultation")
public class Consultation implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 咨询ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 设备ID
     */
    private Long equipmentId;
    
    /**
     * 用户ID（如果已登录）
     */
    private Long userId;
    
    /**
     * 联系人姓名
     */
    private String name;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 咨询内容
     */
    private String message;
    
    /**
     * 状态：PENDING待处理,REPLIED已回复,CLOSED已关闭
     */
    private String status;
    
    /**
     * 回复内容
     */
    private String reply;
    
    /**
     * 回复人ID
     */
    private Long repliedBy;
    
    /**
     * 回复时间
     */
    private LocalDateTime repliedAt;
    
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
}
