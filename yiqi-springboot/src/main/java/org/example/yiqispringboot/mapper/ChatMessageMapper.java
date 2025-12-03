package org.example.yiqispringboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.yiqispringboot.entity.ChatMessage;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 聊天消息Mapper
 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}
