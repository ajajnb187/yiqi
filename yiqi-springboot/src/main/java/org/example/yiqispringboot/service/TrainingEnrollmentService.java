package org.example.yiqispringboot.service;

import java.util.List;
import java.util.Map;

import org.example.yiqispringboot.entity.TrainingEnrollment;
import org.example.yiqispringboot.vo.TrainingEnrollmentVO;

import com.baomidou.mybatisplus.extension.service.IService;

public interface TrainingEnrollmentService extends IService<TrainingEnrollment> {
    
    /**
     * 报名培训
     */
    TrainingEnrollment enroll(Long trainingId, Long userId);
    
    /**
     * 取消报名
     */
    void cancelEnrollment(Long trainingId, Long userId);
    
    /**
     * 请假（修改备注）
     */
    void requestLeave(Long enrollmentId, String reason);
    
    /**
     * 签到
     */
    void checkIn(Long enrollmentId);
    
    /**
     * 获取用户的报名记录（包含培训信息）
     */
    List<TrainingEnrollmentVO> getMyEnrollments(Long userId);
    
    /**
     * 检查是否已报名
     */
    boolean isEnrolled(Long trainingId, Long userId);
    
    /**
     * 获取培训的学员名单（包含用户信息）
     */
    List<Map<String, Object>> getEnrollmentsByTrainingId(Long trainingId);
    
    /**
     * 审核通过报名
     */
    void approveEnrollment(Long enrollmentId);
    
    /**
     * 拒绝报名
     */
    void rejectEnrollment(Long enrollmentId, String reason);
}
