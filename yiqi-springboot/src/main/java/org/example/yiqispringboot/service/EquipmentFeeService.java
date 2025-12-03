package org.example.yiqispringboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.yiqispringboot.entity.EquipmentFee;

import java.math.BigDecimal;
import java.util.List;

/**
 * 设备收费标准Service
 */
public interface EquipmentFeeService extends IService<EquipmentFee> {
    
    /**
     * 根据设备ID获取收费标准列表
     */
    List<EquipmentFee> listByEquipmentId(Long equipmentId);
    
    /**
     * 计算预约费用
     */
    BigDecimal calculateFee(Long equipmentId, String userType, Integer duration);
    
    /**
     * 保存或更新收费标准
     */
    boolean saveOrUpdateFee(EquipmentFee fee);
}




