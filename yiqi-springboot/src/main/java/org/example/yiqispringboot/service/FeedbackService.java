package org.example.yiqispringboot.service;

import org.example.yiqispringboot.entity.Feedback;

import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 反馈Service接口
 */
public interface FeedbackService extends IService<Feedback> {
    
    /**
     * 提交反馈
     */
    boolean submitFeedback(Feedback feedback, Long userId);
    
    /**
     * 回复反馈
     */
    boolean replyFeedback(Long id, String reply, Long replierId);
}
