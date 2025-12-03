package org.example.yiqispringboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 课题管理实体
 */
@Data
@TableName("project")
public class Project implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 课题ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 课题编号
     */
    private String projectCode;
    
    /**
     * 课题名称
     */
    private String projectName;
    
    /**
     * 负责人ID
     */
    private Long userId;
    
    /**
     * 研究领域
     */
    private String researchField;
    
    /**
     * 开始日期
     */
    private LocalDate startDate;
    
    /**
     * 结束日期
     */
    private LocalDate endDate;
    
    /**
     * 预算
     */
    private BigDecimal budget;
    
    /**
     * 课题描述
     */
    private String description;
    
    /**
     * 状态：ONGOING进行中,COMPLETED已完成,SUSPENDED暂停
     */
    private String status;
    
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




