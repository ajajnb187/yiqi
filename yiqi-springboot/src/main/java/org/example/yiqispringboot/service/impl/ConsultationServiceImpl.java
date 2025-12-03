package org.example.yiqispringboot.service.impl;

import java.time.LocalDateTime;

import org.example.yiqispringboot.entity.Consultation;
import org.example.yiqispringboot.mapper.ConsultationMapper;
import org.example.yiqispringboot.service.ConsultationService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 咨询服务实现类
 */
@Service
public class ConsultationServiceImpl extends ServiceImpl<ConsultationMapper, Consultation> 
    implements ConsultationService {
    
    @Override
    public void submitConsultation(Consultation consultation) {
        // 设置初始状态
        consultation.setStatus("PENDING");
        this.save(consultation);
    }
    
    @Override
    public void replyConsultation(Long id, String reply, Long repliedBy) {
        Consultation consultation = this.getById(id);
        if (consultation == null) {
            throw new RuntimeException("咨询记录不存在");
        }
        
        consultation.setReply(reply);
        consultation.setRepliedBy(repliedBy);
        consultation.setRepliedAt(LocalDateTime.now());
        consultation.setStatus("REPLIED");
        
        this.updateById(consultation);
    }
}
