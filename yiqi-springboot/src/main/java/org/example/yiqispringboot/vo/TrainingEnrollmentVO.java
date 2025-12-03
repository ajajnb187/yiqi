package org.example.yiqispringboot.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 培训报名记录VO，包含培训信息
 */
@Data
public class TrainingEnrollmentVO {
    
    // 报名记录信息
    private Long id;
    private Long trainingId;
    private Long userId;
    private String status;
    private LocalDateTime attendanceTime;
    private Integer score;
    private String certificateUrl;
    private String remark;
    private LocalDateTime createTime;
    
    // 培训课程信息
    private String trainingTitle;
    private String trainer;
    private LocalDate trainingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String location;
    private String content;
    private String images;  // 培训图片
}
