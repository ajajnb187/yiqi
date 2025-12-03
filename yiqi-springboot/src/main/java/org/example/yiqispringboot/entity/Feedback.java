package org.example.yiqispringboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 留言反馈实体
 */
@Data
@TableName("feedback")
public class Feedback implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 反馈ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 类型：SUGGESTION建议,COMPLAINT投诉,BUG问题,OTHER其他
     */
    private String feedbackType;
    
    /**
     * 标题
     */
    private String title;
    
    /**
     * 内容
     */
    private String content;
    
    /**
     * 图片（JSON数组）
     */
    private String images;
    
    /**
     * 联系方式
     */
    private String contactInfo;
    
    /**
     * 状态：PENDING待处理,PROCESSING处理中,COMPLETED已完成,CLOSED已关闭
     */
    private String status;
    
    /**
     * 回复内容
     */
    private String reply;
    
    /**
     * 回复时间
     */
    private LocalDateTime replyTime;
    
    /**
     * 回复人ID
     */
    private Long replierId;
    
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




