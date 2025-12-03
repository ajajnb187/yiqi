package org.example.yiqispringboot.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.yiqispringboot.common.PageResult;
import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.Training;
import org.example.yiqispringboot.entity.TrainingEnrollment;
import org.example.yiqispringboot.service.TrainingEnrollmentService;
import org.example.yiqispringboot.service.TrainingService;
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

import cn.dev33.satoken.stp.StpUtil;

/**
 * 培训课程Controller
 */
@RestController
@RequestMapping("/training")
public class TrainingController {
    
    @Autowired
    private TrainingService trainingService;
    
    @Autowired
    private TrainingEnrollmentService enrollmentService;
    
    /**
     * 分页查询培训课程
     */
    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(required = false) String status) {
        
        Page<Training> page = new Page<>(current, size);
        LambdaQueryWrapper<Training> wrapper = new LambdaQueryWrapper<>();
        
        if (equipmentId != null) {
            wrapper.eq(Training::getEquipmentId, equipmentId);
        }
        
        if (status != null && !status.trim().isEmpty()) {
            wrapper.eq(Training::getStatus, status);
        }
        
        wrapper.orderByDesc(Training::getTrainingDate);
        
        IPage<Training> pageResult = trainingService.page(page, wrapper);
        
        // 获取当前用户ID
        Long userId = null;
        try {
            userId = StpUtil.getLoginIdAsLong();
        } catch (Exception e) {
            // 未登录用户
        }
        
        // 为每个培训添加报名状态
        List<Map<String, Object>> records = new ArrayList<>();
        for (Training training : pageResult.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", training.getId());
            map.put("title", training.getTitle());
            map.put("equipmentId", training.getEquipmentId());
            map.put("instructor", training.getTrainer());  // 讲师字段
            map.put("trainer", training.getTrainer());
            map.put("trainingDate", training.getTrainingDate());
            map.put("startTime", training.getStartTime());
            map.put("endTime", training.getEndTime());
            map.put("location", training.getLocation());
            map.put("capacity", training.getCapacity());
            map.put("enrolledCount", training.getEnrolledCount());
            map.put("content", training.getContent());
            map.put("requirements", training.getRequirements());
            map.put("status", training.getStatus());
            map.put("level", training.getLevel());  // 培训级别
            map.put("images", training.getImages());  // 培训图片
            map.put("createTime", training.getCreateTime());
            map.put("updateTime", training.getUpdateTime());
            
            // 检查报名状态
            if (userId != null) {
                // 获取报名记录的状态
                LambdaQueryWrapper<TrainingEnrollment> enrollWrapper = new LambdaQueryWrapper<>();
                enrollWrapper.eq(TrainingEnrollment::getTrainingId, training.getId());
                enrollWrapper.eq(TrainingEnrollment::getUserId, userId);
                enrollWrapper.orderByDesc(TrainingEnrollment::getCreateTime);
                enrollWrapper.last("LIMIT 1");
                TrainingEnrollment enrollment = enrollmentService.getOne(enrollWrapper);
                
                if (enrollment != null) {
                    // ENROLLED或APPROVED状态都算已报名
                    String enrollStatus = enrollment.getStatus();
                    boolean isEnrolled = "ENROLLED".equals(enrollStatus) || "APPROVED".equals(enrollStatus);
                    map.put("enrolled", isEnrolled);
                    map.put("enrollmentStatus", enrollStatus);
                    map.put("enrollmentId", enrollment.getId());
                } else {
                    map.put("enrolled", false);
                    map.put("enrollmentStatus", null);
                }
            } else {
                map.put("enrolled", false);
                map.put("enrollmentStatus", null);
            }
            
            records.add(map);
        }
        
        return Result.success(new PageResult<>(
                pageResult.getTotal(),
                records,
                pageResult.getCurrent(),
                pageResult.getSize()
        ));
    }
    
    /**
     * 获取培训详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getDetail(@PathVariable Long id) {
        Training training = trainingService.getById(id);
        if (training == null) {
            return Result.error("培训课程不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", training.getId());
        result.put("title", training.getTitle());
        result.put("equipmentId", training.getEquipmentId());
        result.put("trainer", training.getTrainer());
        result.put("trainingDate", training.getTrainingDate());
        result.put("startTime", training.getStartTime());
        result.put("endTime", training.getEndTime());
        result.put("location", training.getLocation());
        result.put("capacity", training.getCapacity());
        result.put("enrolledCount", training.getEnrolledCount());
        result.put("content", training.getContent());
        result.put("requirements", training.getRequirements());
        result.put("status", training.getStatus());
        result.put("level", training.getLevel());
        result.put("images", training.getImages());
        result.put("createTime", training.getCreateTime());
        result.put("updateTime", training.getUpdateTime());
        
        // 检查当前用户的报名状态
        try {
            Long userId = StpUtil.getLoginIdAsLong();
            LambdaQueryWrapper<TrainingEnrollment> enrollWrapper = new LambdaQueryWrapper<>();
            enrollWrapper.eq(TrainingEnrollment::getTrainingId, id);
            enrollWrapper.eq(TrainingEnrollment::getUserId, userId);
            enrollWrapper.orderByDesc(TrainingEnrollment::getCreateTime);
            enrollWrapper.last("LIMIT 1");
            TrainingEnrollment enrollment = enrollmentService.getOne(enrollWrapper);
            
            if (enrollment != null) {
                // ENROLLED或APPROVED状态都算已报名，其他状态（ATTENDED/PASSED/FAILED/CANCELLED）不算
                String enrollStatus = enrollment.getStatus();
                boolean isEnrolled = "ENROLLED".equals(enrollStatus) || "APPROVED".equals(enrollStatus);
                result.put("enrolled", isEnrolled);
                result.put("enrollmentStatus", enrollStatus);
                result.put("enrollmentId", enrollment.getId());
            } else {
                result.put("enrolled", false);
                result.put("enrollmentStatus", null);
            }
        } catch (Exception e) {
            // 未登录用户
            result.put("enrolled", false);
            result.put("enrollmentStatus", null);
        }
        
        return Result.success(result);
    }
    
    /**
     * 获取即将开始的培训
     */
    @GetMapping("/upcoming")
    public Result<List<Training>> getUpcoming() {
        LambdaQueryWrapper<Training> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Training::getStatus, "UPCOMING");
        wrapper.ge(Training::getTrainingDate, LocalDate.now());
        wrapper.orderByAsc(Training::getTrainingDate);
        wrapper.last("LIMIT 10");
        List<Training> list = trainingService.list(wrapper);
        return Result.success(list);
    }
    
    /**
     * 创建培训课程
     */
    @PostMapping
    public Result<String> create(@RequestBody Training training) {
        // 验证必填字段
        if (training.getTitle() == null || training.getTitle().trim().isEmpty()) {
            return Result.error("培训标题不能为空");
        }
        if (training.getTrainingDate() == null) {
            return Result.error("培训日期不能为空");
        }
        if (training.getStartTime() == null) {
            return Result.error("培训开始时间不能为空");
        }
        if (training.getEndTime() == null) {
            return Result.error("培训结束时间不能为空");
        }
        if (training.getCapacity() == null || training.getCapacity() <= 0) {
            return Result.error("容纳人数必须大于0");
        }
        
        // 设置默认值
        training.setEnrolledCount(0);
        training.setStatus("UPCOMING");
        
        boolean success = trainingService.save(training);
        return success ? Result.success("创建成功") : Result.error("创建失败");
    }
    
    /**
     * 更新培训课程
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Training training) {
        training.setId(id);
        boolean success = trainingService.updateById(training);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 删除培训课程
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = trainingService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
    
    /**
     * 报名培训
     */
    @PostMapping("/enroll")
    public Result<String> enroll(@RequestParam Long trainingId) {
        try {
            Long userId = StpUtil.getLoginIdAsLong();
            enrollmentService.enroll(trainingId, userId);
            return Result.success("报名成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 取消报名
     */
    @DeleteMapping("/enroll")
    public Result<String> cancelEnrollment(@RequestParam Long trainingId) {
        Long userId = StpUtil.getLoginIdAsLong();
        enrollmentService.cancelEnrollment(trainingId, userId);
        return Result.success("取消报名成功");
    }
    
    /**
     * 获取我的报名记录
     */
    @GetMapping("/my-enrollments")
    public Result<List<org.example.yiqispringboot.vo.TrainingEnrollmentVO>> getMyEnrollments() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<org.example.yiqispringboot.vo.TrainingEnrollmentVO> list = enrollmentService.getMyEnrollments(userId);
        return Result.success(list);
    }
    
    /**
     * 请假
     */
    @PostMapping("/enroll/{id}/leave")
    public Result<String> requestLeave(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String reason = params.get("reason");
        enrollmentService.requestLeave(id, reason);
        return Result.success("请假申请已提交");
    }
    
    /**
     * 签到
     */
    @PostMapping("/enroll/{id}/checkin")
    public Result<String> checkIn(@PathVariable Long id) {
        enrollmentService.checkIn(id);
        return Result.success("签到成功");
    }
    
    /**
     * 获取培训的学员名单
     */
    @GetMapping("/{id}/enrollments")
    public Result<List<Map<String, Object>>> getEnrollments(@PathVariable Long id) {
        try {
            List<Map<String, Object>> enrollments = enrollmentService.getEnrollmentsByTrainingId(id);
            return Result.success(enrollments);
        } catch (Exception e) {
            return Result.error("获取学员名单失败：" + e.getMessage());
        }
    }
    
    /**
     * 审核报名（批准）
     */
    @PutMapping("/enroll/{id}/approve")
    public Result<String> approveEnrollment(@PathVariable Long id) {
        try {
            enrollmentService.approveEnrollment(id);
            return Result.success("审核通过");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 审核报名（拒绝）
     */
    @PutMapping("/enroll/{id}/reject")
    public Result<String> rejectEnrollment(@PathVariable Long id, @RequestBody(required = false) Map<String, String> params) {
        try {
            String reason = params != null ? params.get("reason") : "";
            enrollmentService.rejectEnrollment(id, reason);
            return Result.success("已拒绝报名");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取培训统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Long userId = StpUtil.getLoginIdAsLong();
        
        Map<String, Object> stats = new HashMap<>();
        
        // 总培训课程数
        long totalCourses = trainingService.count();
        stats.put("totalCourses", totalCourses);
        
        // 总参训人数（所有报名记录的总和）
        long totalStudents = enrollmentService.count();
        stats.put("totalStudents", totalStudents);
        
        // 我的证书数（已通过的培训）
        LambdaQueryWrapper<TrainingEnrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingEnrollment::getUserId, userId);
        wrapper.in(TrainingEnrollment::getStatus, "PASSED", "ATTENDED");
        wrapper.isNotNull(TrainingEnrollment::getCertificateUrl);
        long myCertificates = enrollmentService.count(wrapper);
        stats.put("myCertificates", myCertificates);
        
        return Result.success(stats);
    }
}



