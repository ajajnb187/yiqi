package org.example.yiqispringboot.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.yiqispringboot.entity.Training;
import org.example.yiqispringboot.entity.TrainingEnrollment;
import org.example.yiqispringboot.entity.User;
import org.example.yiqispringboot.mapper.TrainingEnrollmentMapper;
import org.example.yiqispringboot.service.TrainingEnrollmentService;
import org.example.yiqispringboot.service.TrainingService;
import org.example.yiqispringboot.service.UserService;
import org.example.yiqispringboot.vo.TrainingEnrollmentVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

@Service
public class TrainingEnrollmentServiceImpl extends ServiceImpl<TrainingEnrollmentMapper, TrainingEnrollment> implements TrainingEnrollmentService {
    
    @Autowired
    private TrainingService trainingService;
    
    @Autowired
    private UserService userService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TrainingEnrollment enroll(Long trainingId, Long userId) {
        // 检查培训是否存在
        Training training = trainingService.getById(trainingId);
        if (training == null) {
            throw new RuntimeException("培训不存在");
        }
        
        // 检查状态
        if (!"UPCOMING".equals(training.getStatus())) {
            throw new RuntimeException("该培训不在报名期间");
        }
        
        // 检查是否已满员
        if (training.getEnrolledCount() >= training.getCapacity()) {
            throw new RuntimeException("培训已满员");
        }
        
        try {
            // 检查是否存在任何报名记录（由于唯一索引uk_training_user，必须先查询）
            LambdaQueryWrapper<TrainingEnrollment> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(TrainingEnrollment::getTrainingId, trainingId);
            queryWrapper.eq(TrainingEnrollment::getUserId, userId);
            TrainingEnrollment existingEnrollment = this.getOne(queryWrapper);
            
            TrainingEnrollment enrollment;
            boolean shouldIncreaseCount = false;
            
            if (existingEnrollment != null) {
                String status = existingEnrollment.getStatus();
                
                // 已报名状态，不能重复报名
                if ("ENROLLED".equals(status)) {
                    throw new RuntimeException("您已报名该培训");
                }
                
                // 已参加、已通过、未通过状态，不能再次报名
                if ("ATTENDED".equals(status) || "PASSED".equals(status) || "FAILED".equals(status)) {
                    throw new RuntimeException("您已参加过该培训，不能再次报名");
                }
                
                // 已取消状态，可以重新报名（更新状态）
                if ("CANCELLED".equals(status)) {
                    existingEnrollment.setStatus("ENROLLED");
                    existingEnrollment.setUpdateTime(LocalDateTime.now());
                    this.updateById(existingEnrollment);
                    enrollment = existingEnrollment;
                    shouldIncreaseCount = true; // 从已取消恢复，需要增加人数
                } else {
                    // 其他未知状态，不允许报名
                    throw new RuntimeException("当前状态不允许报名");
                }
            } else {
                // 没有记录，创建新的报名记录
                enrollment = new TrainingEnrollment();
                enrollment.setTrainingId(trainingId);
                enrollment.setUserId(userId);
                enrollment.setStatus("ENROLLED");
                this.save(enrollment);
                shouldIncreaseCount = true; // 新建记录，需要增加人数
            }
            
            // 更新培训报名人数
            if (shouldIncreaseCount) {
                training.setEnrolledCount(training.getEnrolledCount() + 1);
                trainingService.updateById(training);
            }
            
            return enrollment;
            
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 捕获重复键异常（并发情况下可能发生）
            throw new RuntimeException("您已报名该培训，请勿重复操作");
        }
    }
    
    @Override
    @Transactional
    public void cancelEnrollment(Long trainingId, Long userId) {
        LambdaQueryWrapper<TrainingEnrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingEnrollment::getTrainingId, trainingId);
        wrapper.eq(TrainingEnrollment::getUserId, userId);
        wrapper.in(TrainingEnrollment::getStatus, "ENROLLED", "APPROVED");
        
        TrainingEnrollment enrollment = this.getOne(wrapper);
        if (enrollment == null) {
            throw new RuntimeException("未找到可取消的报名记录");
        }
        
        // 直接取消
        enrollment.setStatus("CANCELLED");
        this.updateById(enrollment);
        
        // 减少培训报名人数
        Training training = trainingService.getById(trainingId);
        if (training != null && training.getEnrolledCount() > 0) {
            training.setEnrolledCount(training.getEnrolledCount() - 1);
            trainingService.updateById(training);
        }
    }
    
    @Override
    public void requestLeave(Long enrollmentId, String reason) {
        TrainingEnrollment enrollment = this.getById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        // 添加请假备注，但保持状态为ENROLLED
        enrollment.setRemark("请假原因: " + reason);
        enrollment.setUpdateTime(LocalDateTime.now());
        this.updateById(enrollment);
    }
    
    @Override
    public void checkIn(Long enrollmentId) {
        TrainingEnrollment enrollment = this.getById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        enrollment.setStatus("ATTENDED");
        enrollment.setAttendanceTime(LocalDateTime.now());
        this.updateById(enrollment);
    }
    
    @Override
    public List<TrainingEnrollmentVO> getMyEnrollments(Long userId) {
        LambdaQueryWrapper<TrainingEnrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingEnrollment::getUserId, userId);
        wrapper.orderByDesc(TrainingEnrollment::getCreateTime);
        List<TrainingEnrollment> enrollments = this.list(wrapper);
        
        // 关联查询培训信息
        List<TrainingEnrollmentVO> result = new ArrayList<>();
        for (TrainingEnrollment enrollment : enrollments) {
            TrainingEnrollmentVO vo = new TrainingEnrollmentVO();
            BeanUtils.copyProperties(enrollment, vo);
            
            // 查询培训课程信息
            Training training = trainingService.getById(enrollment.getTrainingId());
            if (training != null) {
                vo.setTrainingTitle(training.getTitle());
                vo.setTrainer(training.getTrainer());
                vo.setTrainingDate(training.getTrainingDate());
                vo.setStartTime(training.getStartTime());
                vo.setEndTime(training.getEndTime());
                vo.setLocation(training.getLocation());
                vo.setContent(training.getContent());
                vo.setImages(training.getImages());
            }
            
            result.add(vo);
        }
        
        return result;
    }
    
    @Override
    public boolean isEnrolled(Long trainingId, Long userId) {
        LambdaQueryWrapper<TrainingEnrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingEnrollment::getTrainingId, trainingId);
        wrapper.eq(TrainingEnrollment::getUserId, userId);
        wrapper.eq(TrainingEnrollment::getStatus, "ENROLLED");
        return this.count(wrapper) > 0;
    }
    
    @Override
    public List<Map<String, Object>> getEnrollmentsByTrainingId(Long trainingId) {
        LambdaQueryWrapper<TrainingEnrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingEnrollment::getTrainingId, trainingId);
        wrapper.orderByDesc(TrainingEnrollment::getCreateTime);
        List<TrainingEnrollment> enrollments = this.list(wrapper);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (TrainingEnrollment enrollment : enrollments) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", enrollment.getId());
            map.put("trainingId", enrollment.getTrainingId());
            map.put("userId", enrollment.getUserId());
            map.put("status", enrollment.getStatus());
            map.put("createTime", enrollment.getCreateTime());
            map.put("attendanceTime", enrollment.getAttendanceTime());
            map.put("score", enrollment.getScore());
            map.put("certificateUrl", enrollment.getCertificateUrl());
            map.put("remark", enrollment.getRemark());
            
            // 查询用户信息
            User user = userService.getById(enrollment.getUserId());
            if (user != null) {
                map.put("userName", user.getRealName());
                map.put("userNo", user.getStudentId());
                map.put("userPhone", user.getPhone());
            }
            
            result.add(map);
        }
        
        return result;
    }
    
    @Override
    @Transactional
    public void approveEnrollment(Long enrollmentId) {
        TrainingEnrollment enrollment = this.getById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        String currentStatus = enrollment.getStatus();
        
        // 根据当前状态决定批准后的状态
        if ("ENROLLED".equals(currentStatus)) {
            // 报名审核通过
            enrollment.setStatus("APPROVED");
        } else if ("CANCEL_PENDING".equals(currentStatus)) {
            // 批准取消申请
            enrollment.setStatus("CANCELLED");
            // 减少培训报名人数
            Training training = trainingService.getById(enrollment.getTrainingId());
            if (training != null && training.getEnrolledCount() > 0) {
                training.setEnrolledCount(training.getEnrolledCount() - 1);
                trainingService.updateById(training);
            }
        } else if ("LEAVE_PENDING".equals(currentStatus)) {
            // 批准请假申请
            enrollment.setStatus("APPROVED_LEAVE");
        }
        
        enrollment.setUpdateTime(LocalDateTime.now());
        this.updateById(enrollment);
    }
    
    @Override
    @Transactional
    public void rejectEnrollment(Long enrollmentId, String reason) {
        TrainingEnrollment enrollment = this.getById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        String currentStatus = enrollment.getStatus();
        
        // 根据当前状态决定拒绝后的状态
        if ("ENROLLED".equals(currentStatus)) {
            // 拒绝报名申请
            enrollment.setStatus("REJECTED");
            // 减少培训报名人数
            Training training = trainingService.getById(enrollment.getTrainingId());
            if (training != null && training.getEnrolledCount() > 0) {
                training.setEnrolledCount(training.getEnrolledCount() - 1);
                trainingService.updateById(training);
            }
        } else if ("CANCEL_PENDING".equals(currentStatus)) {
            // 拒绝取消申请，保持APPROVED状态
            enrollment.setStatus("APPROVED");
        } else if ("LEAVE_PENDING".equals(currentStatus)) {
            // 拒绝请假申请，保持APPROVED状态
            enrollment.setStatus("APPROVED");
        }
        
        enrollment.setRemark(reason);
        enrollment.setUpdateTime(LocalDateTime.now());
        this.updateById(enrollment);
    }
}
