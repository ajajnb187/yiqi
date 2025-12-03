package org.example.yiqispringboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.yiqispringboot.entity.Equipment;
import org.example.yiqispringboot.mapper.EquipmentMapper;
import org.example.yiqispringboot.service.EquipmentService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 设备Service实现
 */
@Service
public class EquipmentServiceImpl extends ServiceImpl<EquipmentMapper, Equipment> implements EquipmentService {
    
    @Override
    public IPage<Equipment> pageQuery(Integer current, Integer size, String keyword, Long categoryId, String status, String college) {
        Page<Equipment> page = new Page<>(current, size);
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索（设备名称、型号、厂家）
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Equipment::getEquipmentName, keyword)
                    .or().like(Equipment::getModel, keyword)
                    .or().like(Equipment::getManufacturer, keyword)
                    .or().like(Equipment::getSpecifications, keyword));
        }
        
        // 分类筛选
        if (categoryId != null) {
            wrapper.eq(Equipment::getCategoryId, categoryId);
        }
        
        // 状态筛选
        if (status != null && !status.trim().isEmpty()) {
            wrapper.eq(Equipment::getStatus, status);
        }
        
        // 学院筛选
        if (college != null && !college.trim().isEmpty()) {
            wrapper.eq(Equipment::getCollege, college);
        }
        
        // 只查询共享设备
        wrapper.eq(Equipment::getIsShared, 1);
        
        // 按更新时间倒序
        wrapper.orderByDesc(Equipment::getUpdateTime);
        
        return this.page(page, wrapper);
    }
    
    @Override
    public Equipment getDetail(Long id) {
        Equipment equipment = this.getById(id);
        if (equipment != null) {
            // 增加浏览次数
            equipment.setViewCount(equipment.getViewCount() + 1);
            this.updateById(equipment);
        }
        return equipment;
    }
    
    @Override
    public List<Equipment> listByCategory(Long categoryId) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getCategoryId, categoryId);
        wrapper.eq(Equipment::getIsShared, 1);
        wrapper.orderByDesc(Equipment::getReservationCount);
        return this.list(wrapper);
    }
    
    @Override
    public List<Equipment> search(String keyword) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(Equipment::getEquipmentName, keyword)
                .or().like(Equipment::getModel, keyword)
                .or().like(Equipment::getManufacturer, keyword)
                .or().like(Equipment::getSpecifications, keyword));
        wrapper.eq(Equipment::getIsShared, 1);
        wrapper.orderByDesc(Equipment::getViewCount);
        return this.list(wrapper);
    }
    
    @Override
    public boolean updateStatus(Long id, String status, String reason) {
        Equipment equipment = this.getById(id);
        if (equipment == null) {
            throw new RuntimeException("设备不存在");
        }
        
        equipment.setStatus(status);
        return this.updateById(equipment);
    }
    
    @Override
    public void increaseReservationCount(Long id) {
        Equipment equipment = this.getById(id);
        if (equipment != null) {
            equipment.setReservationCount(equipment.getReservationCount() + 1);
            this.updateById(equipment);
        }
    }
    
    @Override
    public void increaseUsageTime(Long id, Integer hours) {
        Equipment equipment = this.getById(id);
        if (equipment != null) {
            equipment.setUsageTime(equipment.getUsageTime() + hours);
            this.updateById(equipment);
        }
    }
}




