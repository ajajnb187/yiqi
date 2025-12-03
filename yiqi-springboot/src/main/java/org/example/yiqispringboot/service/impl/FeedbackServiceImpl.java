package org.example.yiqispringboot.service.impl;

import java.time.LocalDateTime;

import org.example.yiqispringboot.entity.Feedback;
import org.example.yiqispringboot.mapper.FeedbackMapper;
import org.example.yiqispringboot.service.FeedbackService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 反馈Service实现
 */
@Service
public class FeedbackServiceImpl extends ServiceImpl<FeedbackMapper, Feedback> implements FeedbackService {
    
    @Override
    public boolean submitFeedback(Feedback feedback, Long userId) {
        feedback.setUserId(userId);
        feedback.setStatus("PENDING");
        return save(feedback);
    }
    
    @Override
    public boolean replyFeedback(Long id, String reply, Long replierId) {
        Feedback feedback = getById(id);
        if (feedback == null) {
            return false;
        }
        feedback.setReply(reply);
        feedback.setReplyTime(LocalDateTime.now());
        feedback.setReplierId(replierId);
        feedback.setStatus("COMPLETED");
        return updateById(feedback);
    }
}
