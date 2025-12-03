package org.example.yiqispringboot.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * 培训课程实体
 */
@Data
@TableName("training")
public class Training implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 培训ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 培训标题
     */
    private String title;
    
    /**
     * 培训级别：基础、中级、高级
     */
    private String level;
    
    /**
     * 关联设备ID
     */
    private Long equipmentId;
    
    /**
     * 培训讲师
     */
    private String trainer;
    
    /**
     * 培训日期
     */
    private LocalDate trainingDate;
    
    /**
     * 开始时间
     */
    private LocalTime startTime;
    
    /**
     * 结束时间
     */
    private LocalTime endTime;
    
    /**
     * 培训地点
     */
    private String location;
    
    /**
     * 容纳人数
     */
    private Integer capacity;
    
    /**
     * 已报名人数
     */
    private Integer enrolledCount;
    
    /**
     * 培训内容
     */
    private String content;
    
    /**
     * 参加要求
     */
    private String requirements;
    
    /**
     * 状态：UPCOMING待开始,ONGOING进行中,COMPLETED已完成,CANCELLED已取消
     */
    private String status;
    
    /**
     * 培训图片（JSON数组或单个URL）
     */
    private String images;
    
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






