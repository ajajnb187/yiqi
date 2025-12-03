package org.example.yiqispringboot.service;

import org.example.yiqispringboot.entity.Consultation;

import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 咨询服务接口
 */
public interface ConsultationService extends IService<Consultation> {
    
    /**
     * 提交咨询
     */
    void submitConsultation(Consultation consultation);
    
    /**
     * 回复咨询
     */
    void replyConsultation(Long id, String reply, Long repliedBy);
}
