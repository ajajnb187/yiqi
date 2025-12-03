package org.example.yiqispringboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.yiqispringboot.entity.EquipmentFee;
import org.example.yiqispringboot.mapper.EquipmentFeeMapper;
import org.example.yiqispringboot.service.EquipmentFeeService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 设备收费标准ServiceImpl
 */
@Service
public class EquipmentFeeServiceImpl extends ServiceImpl<EquipmentFeeMapper, EquipmentFee> implements EquipmentFeeService {
    
    @Override
    public List<EquipmentFee> listByEquipmentId(Long equipmentId) {
        LambdaQueryWrapper<EquipmentFee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentFee::getEquipmentId, equipmentId)
                .eq(EquipmentFee::getIsActive, 1)
                .orderByAsc(EquipmentFee::getUserType);
        return list(wrapper);
    }
    
    @Override
    public BigDecimal calculateFee(Long equipmentId, String userType, Integer duration) {
        LambdaQueryWrapper<EquipmentFee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentFee::getEquipmentId, equipmentId)
                .eq(EquipmentFee::getUserType, userType)
                .eq(EquipmentFee::getIsActive, 1);
        
        EquipmentFee fee = getOne(wrapper);
        if (fee == null) {
            return BigDecimal.ZERO;
        }
        
        // 根据计费类型计算费用
        if ("HOUR".equals(fee.getChargeType())) {
            // 按小时计费
            int actualDuration = duration;
            if (fee.getMinChargeTime() != null && duration < fee.getMinChargeTime()) {
                actualDuration = fee.getMinChargeTime();
            }
            BigDecimal hours = new BigDecimal(actualDuration).divide(new BigDecimal(60), 2, RoundingMode.HALF_UP);
            return fee.getUnitPrice().multiply(hours).setScale(2, RoundingMode.HALF_UP);
        } else if ("TIMES".equals(fee.getChargeType())) {
            // 按次计费
            return fee.getUnitPrice();
        } else if ("SAMPLE".equals(fee.getChargeType())) {
            // 按样品计费（需要传入样品数量，这里默认为1）
            return fee.getUnitPrice();
        }
        
        return BigDecimal.ZERO;
    }
    
    @Override
    public boolean saveOrUpdateFee(EquipmentFee fee) {
        if (fee.getId() != null) {
            return updateById(fee);
        } else {
            return save(fee);
        }
    }
}




