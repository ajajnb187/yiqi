package org.example.yiqispringboot.controller;

import java.util.List;

import org.example.yiqispringboot.common.PageResult;
import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.Feedback;
import org.example.yiqispringboot.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import cn.dev33.satoken.stp.StpUtil;

/**
 * 反馈Controller
 */
@RestController
@RequestMapping("/feedback")
public class FeedbackController {
    
    @Autowired
    private FeedbackService feedbackService;
    
    /**
     * 提交反馈
     */
    @PostMapping("/submit")
    public Result<String> submitFeedback(@RequestBody Feedback feedback) {
        Long userId = null;
        try {
            userId = StpUtil.getLoginIdAsLong();
        } catch (Exception e) {
            // 未登录用户也可以提交反馈
            userId = 0L;
        }
        
        boolean success = feedbackService.submitFeedback(feedback, userId);
        return success ? Result.success("提交成功") : Result.error("提交失败");
    }
    
    /**
     * 获取当前用户的反馈列表
     */
    @GetMapping("/list")
    public Result<List<Feedback>> getFeedbackList(@RequestParam(required = false) String status) {
        Long userId = null;
        try {
            userId = StpUtil.getLoginIdAsLong();
        } catch (Exception e) {
            return Result.error("请先登录");
        }
        
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        // 只查询当前用户的反馈
        wrapper.eq(Feedback::getUserId, userId);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Feedback::getStatus, status);
        }
        wrapper.orderByDesc(Feedback::getCreateTime);
        List<Feedback> list = feedbackService.list(wrapper);
        return Result.success(list);
    }
    
    /**
     * 分页查询反馈（管理员）
     */
    @GetMapping("/page")
    public Result<PageResult<Feedback>> getFeedbackPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String feedbackType,
            @RequestParam(required = false) String keyword) {
        
        Page<Feedback> page = new Page<>(current, size);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null && !status.trim().isEmpty()) {
            wrapper.eq(Feedback::getStatus, status);
        }
        
        if (feedbackType != null && !feedbackType.trim().isEmpty()) {
            wrapper.eq(Feedback::getFeedbackType, feedbackType);
        }
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Feedback::getTitle, keyword)
                             .or().like(Feedback::getContent, keyword));
        }
        
        wrapper.orderByDesc(Feedback::getCreateTime);
        
        IPage<Feedback> pageResult = feedbackService.page(page, wrapper);
        return Result.success(new PageResult<>(
                pageResult.getTotal(),
                pageResult.getRecords(),
                pageResult.getCurrent(),
                pageResult.getSize()
        ));
    }
    
    /**
     * 回复反馈（管理员）
     */
    @PutMapping("/{id}/reply")
    public Result<String> replyFeedback(@PathVariable Long id, @RequestBody java.util.Map<String, String> params) {
        Long replierId = StpUtil.getLoginIdAsLong();
        String reply = params.get("reply");
        
        boolean success = feedbackService.replyFeedback(id, reply, replierId);
        return success ? Result.success("回复成功") : Result.error("回复失败");
    }
    
    /**
     * 批量删除反馈（管理员）
     */
    @DeleteMapping("/batch")
    public Result<String> batchDeleteFeedback(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的反馈");
        }
        boolean success = feedbackService.removeByIds(ids);
        return success ? Result.success("批量删除成功") : Result.error("批量删除失败");
    }
    
    /**
     * 更新反馈状态（管理员）
     */
    @PutMapping("/{id}/status")
    public Result<String> updateFeedbackStatus(@PathVariable Long id, @RequestParam String status) {
        Feedback feedback = feedbackService.getById(id);
        if (feedback == null) {
            return Result.error("反馈不存在");
        }
        feedback.setStatus(status);
        boolean success = feedbackService.updateById(feedback);
        return success ? Result.success("状态更新成功") : Result.error("状态更新失败");
    }
}
