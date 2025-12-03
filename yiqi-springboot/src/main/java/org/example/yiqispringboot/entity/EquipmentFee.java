package org.example.yiqispringboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备收费标准实体
 */
@Data
@TableName("equipment_fee")
public class EquipmentFee implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 收费ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 设备ID
     */
    private Long equipmentId;
    
    /**
     * 用户类型：INTERNAL校内,EXTERNAL校外
     */
    private String userType;
    
    /**
     * 计费类型：HOUR按小时,SAMPLE按样品,TIMES按次
     */
    private String chargeType;
    
    /**
     * 单价
     */
    private BigDecimal unitPrice;
    
    /**
     * 单位
     */
    private String unit;
    
    /**
     * 最低计费时长（分钟）
     */
    private Integer minChargeTime;
    
    /**
     * 收费说明
     */
    private String description;
    
    /**
     * 是否启用：0否，1是
     */
    private Integer isActive;
    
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




