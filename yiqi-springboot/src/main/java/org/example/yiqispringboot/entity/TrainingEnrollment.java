package org.example.yiqispringboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 培训报名记录
 */
@Data
@TableName("training_enrollment")
public class TrainingEnrollment {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 培训ID
     */
    private Long trainingId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 报名状态：ENROLLED已报名,ATTENDED已参加,PASSED已通过,FAILED未通过,CANCELLED已取消
     */
    private String status;
    
    /**
     * 签到时间
     */
    private LocalDateTime attendanceTime;
    
    /**
     * 考核分数
     */
    private Integer score;
    
    /**
     * 证书URL
     */
    private String certificateUrl;
    
    /**
     * 备注（如请假理由）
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
