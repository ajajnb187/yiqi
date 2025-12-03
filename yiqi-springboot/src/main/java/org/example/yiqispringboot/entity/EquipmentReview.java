package org.example.yiqispringboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备评价实体
 */
@Data
@TableName("equipment_review")
public class EquipmentReview implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 评价ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 预约ID
     */
    private Long reservationId;
    
    /**
     * 设备ID
     */
    private Long equipmentId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 服务态度（1-5星）
     */
    private Integer serviceAttitude;
    
    /**
     * 服务质量（1-5星）
     */
    private Integer serviceQuality;
    
    /**
     * 检测性能（1-5星）
     */
    private Integer detectionPerformance;
    
    /**
     * 技术能力（1-5星）
     */
    private Integer technicalAbility;
    
    /**
     * 准确性（1-5星）
     */
    private Integer accuracy;
    
    /**
     * 综合评分
     */
    private BigDecimal overallRating;
    
    /**
     * 评价内容
     */
    private String content;
    
    /**
     * 是否匿名：0否，1是
     */
    private Integer isAnonymous;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}




