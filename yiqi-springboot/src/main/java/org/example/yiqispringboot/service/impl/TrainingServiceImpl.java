package org.example.yiqispringboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.yiqispringboot.entity.Training;
import org.example.yiqispringboot.mapper.TrainingMapper;
import org.example.yiqispringboot.service.TrainingService;
import org.springframework.stereotype.Service;

/**
 * 培训课程Service实现
 */
@Service
public class TrainingServiceImpl extends ServiceImpl<TrainingMapper, Training> implements TrainingService {
    // 培训课程基本CRUD操作由MyBatisPlus提供
    // 报名相关功能已移至TrainingEnrollmentServiceImpl
}


