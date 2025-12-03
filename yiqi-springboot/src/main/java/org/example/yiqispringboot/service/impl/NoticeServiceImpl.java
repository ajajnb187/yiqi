package org.example.yiqispringboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.yiqispringboot.entity.Notice;
import org.example.yiqispringboot.mapper.NoticeMapper;
import org.example.yiqispringboot.service.NoticeService;
import org.springframework.stereotype.Service;

/**
 * 通知公告Service实现
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {
}






