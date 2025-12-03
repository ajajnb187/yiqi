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
 * 帮助文档实体
 */
@Data
@TableName("help_document")
public class HelpDocument implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 文档ID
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
     * 文档类型：GUIDE使用指南, FAQ常见问题, VIDEO视频教程, DOWNLOAD文档下载, RULE规章制度
     */
    private String docType;
    
    /**
     * 分类（用于FAQ分类等）
     */
    private String category;
    
    /**
     * 排序号
     */
    private Integer sortOrder;
    
    /**
     * 浏览次数
     */
    private Integer viewCount;
    
    /**
     * 是否发布：0否，1是
     */
    private Integer isPublished;
    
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
