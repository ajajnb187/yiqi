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
 * 通知公告实体
 */
@Data
@TableName("notice")
public class Notice implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 公告ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 标题
     */
    private String title;
    
    /**
     * 内容
     */
    private String content;
    
    /**
     * 类型：SYSTEM系统公告,EQUIPMENT设备公告,TRAINING培训通知,MAINTENANCE维护通知,OTHER其他
     */
    private String noticeType;
    
    /**
     * 关联设备ID（设备公告）
     */
    private Long equipmentId;
    
    /**
     * 通知摘要
     */
    private String summary;
    
    /**
     * 优先级：NORMAL普通，HIGH重要
     */
    private String priority;
    
    /**
     * 是否置顶：0否，1是
     */
    private Integer isTop;
    
    /**
     * 是否发布：0否，1是
     */
    private Integer isPublished;
    
    /**
     * 浏览次数
     */
    private Integer viewCount;
    
    /**
     * 发布人ID
     */
    private Long publisherId;
    
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
    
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






