package org.example.yiqispringboot.controller;

import java.util.List;

import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.Consultation;
import org.example.yiqispringboot.service.ConsultationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 咨询Controller
 */
@RestController
@RequestMapping("/consultation")
public class ConsultationController {
    
    @Autowired
    private ConsultationService consultationService;
    
    /**
     * 提交咨询
     */
    @PostMapping("/submit")
    public Result<String> submit(@RequestBody Consultation consultation) {
        try {
            consultationService.submitConsultation(consultation);
            return Result.success("咨询已提交，我们会尽快联系您");
        } catch (Exception e) {
            return Result.error("提交失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取设备的咨询列表
     */
    @GetMapping("/equipment/{equipmentId}")
    public Result<List<Consultation>> getByEquipment(@PathVariable Long equipmentId) {
        LambdaQueryWrapper<Consultation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consultation::getEquipmentId, equipmentId);
        wrapper.orderByDesc(Consultation::getCreateTime);
        List<Consultation> list = consultationService.list(wrapper);
        return Result.success(list);
    }
    
    /**
     * 获取用户的咨询列表
     */
    @GetMapping("/user/{userId}")
    public Result<List<Consultation>> getByUser(@PathVariable Long userId) {
        LambdaQueryWrapper<Consultation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consultation::getUserId, userId);
        wrapper.orderByDesc(Consultation::getCreateTime);
        List<Consultation> list = consultationService.list(wrapper);
        return Result.success(list);
    }
    
    /**
     * 回复咨询
     */
    @PutMapping("/reply/{id}")
    public Result<String> reply(
        @PathVariable Long id,
        @RequestParam String reply,
        @RequestParam Long repliedBy
    ) {
        try {
            consultationService.replyConsultation(id, reply, repliedBy);
            return Result.success("回复成功");
        } catch (Exception e) {
            return Result.error("回复失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取所有待处理咨询（管理员）
     */
    @GetMapping("/pending")
    public Result<List<Consultation>> getPending() {
        LambdaQueryWrapper<Consultation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consultation::getStatus, "PENDING");
        wrapper.orderByAsc(Consultation::getCreateTime);
        List<Consultation> list = consultationService.list(wrapper);
        return Result.success(list);
    }
}
