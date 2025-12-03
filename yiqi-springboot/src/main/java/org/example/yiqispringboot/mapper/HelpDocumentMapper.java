package org.example.yiqispringboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.yiqispringboot.entity.HelpDocument;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 帮助文档Mapper
 */
@Mapper
public interface HelpDocumentMapper extends BaseMapper<HelpDocument> {
}
