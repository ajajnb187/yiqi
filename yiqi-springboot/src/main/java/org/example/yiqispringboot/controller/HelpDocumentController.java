package org.example.yiqispringboot.controller;

import java.util.List;
import java.util.Map;

import org.example.yiqispringboot.common.PageResult;
import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.HelpDocument;
import org.example.yiqispringboot.service.HelpDocumentService;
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
 * 帮助文档Controller
 */
@RestController
@RequestMapping("/help")
public class HelpDocumentController {
    
    @Autowired
    private HelpDocumentService helpDocumentService;
    
    /**
     * 根据类型获取文档列表
     */
    @GetMapping("/documents")
    public Result<List<HelpDocument>> getDocumentsByType(@RequestParam(required = false) String docType) {
        List<HelpDocument> documents = helpDocumentService.getDocumentsByType(docType);
        return Result.success(documents);
    }
    
    /**
     * 分页查询文档（管理员）
     */
    @GetMapping("/page")
    public Result<PageResult<HelpDocument>> getDocumentPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String docType,
            @RequestParam(required = false) String keyword) {
        
        Page<HelpDocument> page = new Page<>(current, size);
        LambdaQueryWrapper<HelpDocument> wrapper = new LambdaQueryWrapper<>();
        
        if (docType != null && !docType.trim().isEmpty()) {
            wrapper.eq(HelpDocument::getDocType, docType);
        }
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(HelpDocument::getTitle, keyword)
                             .or().like(HelpDocument::getContent, keyword));
        }
        
        wrapper.orderByAsc(HelpDocument::getSortOrder)
               .orderByDesc(HelpDocument::getCreateTime);
        
        IPage<HelpDocument> pageResult = helpDocumentService.page(page, wrapper);
        return Result.success(new PageResult<>(
                pageResult.getTotal(),
                pageResult.getRecords(),
                pageResult.getCurrent(),
                pageResult.getSize()
        ));
    }
    
    /**
     * 获取常见问题（按分类）
     */
    @GetMapping("/faqs")
    public Result<List<HelpDocument>> getFaqs(@RequestParam(required = false) String category) {
        List<HelpDocument> faqs = helpDocumentService.getFaqsByCategory(category);
        return Result.success(faqs);
    }
    
    /**
     * 搜索文档
     */
    @GetMapping("/search")
    public Result<List<HelpDocument>> searchDocuments(@RequestParam String keyword) {
        List<HelpDocument> documents = helpDocumentService.searchDocuments(keyword);
        return Result.success(documents);
    }
    
    /**
     * 获取文档详情
     */
    @GetMapping("/{id}")
    public Result<HelpDocument> getDocumentDetail(@PathVariable Long id) {
        HelpDocument document = helpDocumentService.getById(id);
        if (document != null) {
            // 增加浏览次数
            helpDocumentService.increaseViewCount(id);
            return Result.success(document);
        }
        return Result.error("文档不存在");
    }
    
    /**
     * 获取帮助中心统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = helpDocumentService.getHelpStatistics();
        return Result.success(stats);
    }
    
    /**
     * 创建文档（管理员）
     */
    @PostMapping
    public Result<String> createDocument(@RequestBody HelpDocument document) {
        if (document.getSortOrder() == null) {
            document.setSortOrder(0);
        }
        if (document.getViewCount() == null) {
            document.setViewCount(0);
        }
        if (document.getIsPublished() == null) {
            document.setIsPublished(1);
        }
        boolean success = helpDocumentService.save(document);
        return success ? Result.success("创建成功") : Result.error("创建失败");
    }
    
    /**
     * 更新文档（管理员）
     */
    @PutMapping("/{id}")
    public Result<String> updateDocument(@PathVariable Long id, @RequestBody HelpDocument document) {
        document.setId(id);
        boolean success = helpDocumentService.updateById(document);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 删除文档（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteDocument(@PathVariable Long id) {
        boolean success = helpDocumentService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
    
    /**
     * 批量删除文档（管理员）
     */
    @DeleteMapping("/batch")
    public Result<String> batchDeleteDocuments(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的文档");
        }
        boolean success = helpDocumentService.removeByIds(ids);
        return success ? Result.success("批量删除成功") : Result.error("批量删除失败");
    }
    
    /**
     * 更新发布状态（管理员）
     */
    @PutMapping("/{id}/publish")
    public Result<String> updatePublishStatus(@PathVariable Long id, @RequestParam Integer isPublished) {
        HelpDocument document = helpDocumentService.getById(id);
        if (document == null) {
            return Result.error("文档不存在");
        }
        document.setIsPublished(isPublished);
        boolean success = helpDocumentService.updateById(document);
        return success ? Result.success(isPublished == 1 ? "已发布" : "已取消发布") : Result.error("操作失败");
    }
}
