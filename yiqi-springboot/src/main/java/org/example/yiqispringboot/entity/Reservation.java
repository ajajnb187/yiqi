package org.example.yiqispringboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 预约记录实体
 */
@Data
@TableName("reservation")
public class Reservation implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 预约ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 预约编号
     */
    private String reservationCode;
    
    /**
     * 设备ID
     */
    private Long equipmentId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 关联课题ID
     */
    private Long projectId;
    
    /**
     * 预约类型：SELF_SERVICE自主使用,SAMPLE送样,ASSISTED辅助测试
     */
    private String reservationType;
    
    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime endTime;
    
    /**
     * 使用目的
     */
    private String purpose;
    
    /**
     * 样品信息
     */
    private String sampleInfo;
    
    /**
     * 特殊要求
     */
    private String specialRequirements;
    
    /**
     * 预约状态：PENDING待审核,APPROVED已通过,REJECTED已拒绝,CANCELLED已取消,
     * IN_PROGRESS进行中,COMPLETED已完成,OVERTIME超时,EARLY_FINISH提前结束
     */
    private String status;
    
    /**
     * 审批意见
     */
    private String approvalOpinion;
    
    /**
     * 审批人ID
     */
    private Long approverId;
    
    /**
     * 审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime approvalTime;
    
    /**
     * 实际开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime actualStartTime;
    
    /**
     * 实际结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime actualEndTime;
    
    /**
     * 实际使用时长（分钟）
     */
    private Integer actualDuration;
    
    /**
     * 费用
     */
    private BigDecimal fee;
    
    /**
     * 是否已支付：0否，1是
     */
    private Integer isPaid;
    
    /**
     * 是否迟到：0否，1是
     */
    private Integer isLate;
    
    /**
     * 是否早退：0否，1是
     */
    private Integer isEarlyLeave;
    
    /**
     * 是否超时：0否，1是
     */
    private Integer isOvertime;
    
    /**
     * 是否已评价：0否，1是
     */
    private Integer isReviewed;
    
    /**
     * 备注
     */
    private String remark;
    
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






