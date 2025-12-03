package org.example.yiqispringboot.service;

import java.util.List;
import java.util.Map;

import org.example.yiqispringboot.entity.HelpDocument;

import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 帮助文档Service接口
 */
public interface HelpDocumentService extends IService<HelpDocument> {
    
    /**
     * 根据类型获取文档列表
     */
    List<HelpDocument> getDocumentsByType(String docType);
    
    /**
     * 根据分类获取FAQ
     */
    List<HelpDocument> getFaqsByCategory(String category);
    
    /**
     * 搜索文档
     */
    List<HelpDocument> searchDocuments(String keyword);
    
    /**
     * 增加浏览次数
     */
    void increaseViewCount(Long id);
    
    /**
     * 获取帮助中心统计数据
     */
    Map<String, Object> getHelpStatistics();
}
