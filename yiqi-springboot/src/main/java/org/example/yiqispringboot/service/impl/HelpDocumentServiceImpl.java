package org.example.yiqispringboot.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.example.yiqispringboot.entity.HelpDocument;
import org.example.yiqispringboot.mapper.HelpDocumentMapper;
import org.example.yiqispringboot.service.HelpDocumentService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 帮助文档Service实现
 */
@Service
public class HelpDocumentServiceImpl extends ServiceImpl<HelpDocumentMapper, HelpDocument> implements HelpDocumentService {
    
    @Override
    public List<HelpDocument> getDocumentsByType(String docType) {
        LambdaQueryWrapper<HelpDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HelpDocument::getIsPublished, 1);
        if (docType != null && !docType.isEmpty()) {
            wrapper.eq(HelpDocument::getDocType, docType);
        }
        wrapper.orderByAsc(HelpDocument::getSortOrder, HelpDocument::getId);
        return list(wrapper);
    }
    
    @Override
    public List<HelpDocument> getFaqsByCategory(String category) {
        LambdaQueryWrapper<HelpDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HelpDocument::getIsPublished, 1);
        wrapper.eq(HelpDocument::getDocType, "FAQ");
        if (category != null && !category.isEmpty() && !"全部".equals(category)) {
            wrapper.eq(HelpDocument::getCategory, category);
        }
        wrapper.orderByAsc(HelpDocument::getSortOrder);
        return list(wrapper);
    }
    
    @Override
    public List<HelpDocument> searchDocuments(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getDocumentsByType(null);
        }
        
        LambdaQueryWrapper<HelpDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HelpDocument::getIsPublished, 1);
        wrapper.and(w -> w.like(HelpDocument::getTitle, keyword)
                         .or().like(HelpDocument::getContent, keyword));
        wrapper.orderByDesc(HelpDocument::getViewCount);
        return list(wrapper);
    }
    
    @Override
    public void increaseViewCount(Long id) {
        HelpDocument document = getById(id);
        if (document != null) {
            document.setViewCount(document.getViewCount() + 1);
            updateById(document);
        }
    }
    
    @Override
    public Map<String, Object> getHelpStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总文档数
        long totalCount = count(new LambdaQueryWrapper<HelpDocument>()
                .eq(HelpDocument::getIsPublished, 1));
        stats.put("totalCount", totalCount);
        
        // 各类型文档数量
        List<HelpDocument> allDocs = list(new LambdaQueryWrapper<HelpDocument>()
                .eq(HelpDocument::getIsPublished, 1));
        
        Map<String, Long> typeCount = allDocs.stream()
                .collect(Collectors.groupingBy(HelpDocument::getDocType, Collectors.counting()));
        stats.put("typeCount", typeCount);
        
        // 总浏览量
        long totalViews = allDocs.stream()
                .mapToLong(doc -> doc.getViewCount() != null ? doc.getViewCount() : 0)
                .sum();
        stats.put("totalViews", totalViews);
        
        // 热门文档Top5
        List<HelpDocument> popularDocs = allDocs.stream()
                .sorted((a, b) -> Integer.compare(
                        b.getViewCount() != null ? b.getViewCount() : 0,
                        a.getViewCount() != null ? a.getViewCount() : 0
                ))
                .limit(5)
                .collect(Collectors.toList());
        stats.put("popularDocs", popularDocs);
        
        return stats;
    }
}
