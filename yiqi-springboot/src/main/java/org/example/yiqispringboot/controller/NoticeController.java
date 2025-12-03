package org.example.yiqispringboot.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.example.yiqispringboot.common.PageResult;
import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.Notice;
import org.example.yiqispringboot.service.NoticeService;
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

/**
 * 通知公告Controller
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {
    
    @Autowired
    private NoticeService noticeService;
    
    /**
     * 分页查询通知
     */
    @GetMapping("/page")
    public Result<PageResult<Notice>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String noticeType,
            @RequestParam(required = false) String keyword) {
        
        Page<Notice> page = new Page<>(current, size);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询已发布的
        wrapper.eq(Notice::getIsPublished, 1);
        
        if (noticeType != null && !noticeType.trim().isEmpty()) {
            wrapper.eq(Notice::getNoticeType, noticeType);
        }
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Notice::getTitle, keyword).or().like(Notice::getContent, keyword));
        }
        
        wrapper.orderByDesc(Notice::getIsTop, Notice::getPublishTime);
        
        IPage<Notice> pageResult = noticeService.page(page, wrapper);
        return Result.success(new PageResult<>(
                pageResult.getTotal(),
                pageResult.getRecords(),
                pageResult.getCurrent(),
                pageResult.getSize()
        ));
    }
    
    /**
     * 获取通知详情
     */
    @GetMapping("/{id}")
    public Result<Notice> getDetail(@PathVariable Long id) {
        Notice notice = noticeService.getById(id);
        if (notice != null) {
            // 增加浏览次数
            notice.setViewCount(notice.getViewCount() + 1);
            noticeService.updateById(notice);
            return Result.success(notice);
        }
        return Result.error("通知不存在");
    }
    
    /**
     * 获取置顶通知
     */
    @GetMapping("/top")
    public Result<List<Notice>> getTopNotices() {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getIsPublished, 1);
        wrapper.eq(Notice::getIsTop, 1);
        wrapper.orderByDesc(Notice::getPublishTime);
        wrapper.last("LIMIT 5");
        List<Notice> list = noticeService.list(wrapper);
        return Result.success(list);
    }
    
    /**
     * 创建通知（不自动发布）
     */
    @PostMapping
    public Result<String> create(@RequestBody Notice notice) {
        if (notice.getIsPublished() == null) {
            notice.setIsPublished(0);
        }
        if (notice.getIsPublished() == 1 && notice.getPublishTime() == null) {
            notice.setPublishTime(LocalDateTime.now());
        }
        if (notice.getViewCount() == null) {
            notice.setViewCount(0);
        }
        if (notice.getIsTop() == null) {
            notice.setIsTop(0);
        }
        boolean success = noticeService.save(notice);
        return success ? Result.success("创建成功") : Result.error("创建失败");
    }
    
    /**
     * 发布通知（立即发布）
     */
    @PostMapping("/publish")
    public Result<String> publish(@RequestBody Notice notice) {
        notice.setIsPublished(1);
        notice.setPublishTime(LocalDateTime.now());
        if (notice.getViewCount() == null) {
            notice.setViewCount(0);
        }
        if (notice.getIsTop() == null) {
            notice.setIsTop(0);
        }
        boolean success = noticeService.save(notice);
        return success ? Result.success("发布成功") : Result.error("发布失败");
    }
    
    /**
     * 更新通知（支持路径参数）
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Notice notice) {
        notice.setId(id);
        boolean success = noticeService.updateById(notice);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 更新通知（兼容旧接口）
     */
    @PutMapping("/update")
    public Result<String> updateLegacy(@RequestBody Notice notice) {
        boolean success = noticeService.updateById(notice);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 删除通知
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = noticeService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
    
    /**
     * 置顶/取消置顶
     */
    @PutMapping("/top/{id}")
    public Result<String> toggleTop(@PathVariable Long id, @RequestParam Integer isTop) {
        Notice notice = noticeService.getById(id);
        if (notice == null) {
            return Result.error("通知不存在");
        }
        notice.setIsTop(isTop);
        boolean success = noticeService.updateById(notice);
        return success ? Result.success(isTop == 1 ? "已置顶" : "已取消置顶") : Result.error("操作失败");
    }
    
    /**
     * 标记为已读
     */
    @PutMapping("/read/{id}")
    public Result<String> markAsRead(@PathVariable Long id) {
        // 这里简化处理，实际应该关联用户ID
        // 可以创建一个用户-通知阅读记录表来跟踪每个用户对每条通知的阅读状态
        Notice notice = noticeService.getById(id);
        if (notice == null) {
            return Result.error("通知不存在");
        }
        // 增加浏览次数作为标记已读的简单实现
        notice.setViewCount(notice.getViewCount() + 1);
        boolean success = noticeService.updateById(notice);
        return success ? Result.success("标记成功") : Result.error("标记失败");
    }
    
    /**
     * 批量删除通知
     */
    @DeleteMapping("/batch")
    public Result<String> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的通知");
        }
        boolean success = noticeService.removeByIds(ids);
        return success ? Result.success("批量删除成功") : Result.error("批量删除失败");
    }
}




