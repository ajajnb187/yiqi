package org.example.yiqispringboot.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 预约VO（包含关联的用户和设备信息）
 */
@Data
public class ReservationVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 预约ID
     */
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
     * 设备名称
     */
    private String equipmentName;
    
    /**
     * 设备型号
     */
    private String equipmentModel;
    
    /**
     * 设备图片
     */
    private String equipmentImage;
    
    /**
     * 设备位置
     */
    private String location;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名称
     */
    private String userName;
    
    /**
     * 用户真实姓名
     */
    private String realName;
    
    /**
     * 用户身份类型
     */
    private String userIdentity;
    
    /**
     * 用户学院
     */
    private String college;
    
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
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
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
     * 预约状态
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
    private LocalDateTime approvalTime;
    
    /**
     * 实际开始时间
     */
    private LocalDateTime actualStartTime;
    
    /**
     * 实际结束时间
     */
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
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
