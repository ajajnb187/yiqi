package org.example.yiqispringboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.yiqispringboot.entity.Consultation;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 咨询Mapper
 */
@Mapper
public interface ConsultationMapper extends BaseMapper<Consultation> {
}
