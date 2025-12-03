package org.example.yiqispringboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.yiqispringboot.entity.Equipment;

import java.util.List;

/**
 * 设备Service
 */
public interface EquipmentService extends IService<Equipment> {
    
    /**
     * 分页查询设备
     */
    IPage<Equipment> pageQuery(Integer current, Integer size, String keyword, Long categoryId, String status, String college);
    
    /**
     * 获取设备详情（增加浏览次数）
     */
    Equipment getDetail(Long id);
    
    /**
     * 根据分类ID查询设备列表
     */
    List<Equipment> listByCategory(Long categoryId);
    
    /**
     * 搜索设备
     */
    List<Equipment> search(String keyword);
    
    /**
     * 更新设备状态
     */
    boolean updateStatus(Long id, String status, String reason);
    
    /**
     * 增加预约次数
     */
    void increaseReservationCount(Long id);
    
    /**
     * 增加使用时长
     */
    void increaseUsageTime(Long id, Integer hours);
}




