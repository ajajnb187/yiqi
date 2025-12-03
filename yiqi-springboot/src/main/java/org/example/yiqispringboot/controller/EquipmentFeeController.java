package org.example.yiqispringboot.controller;

import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.EquipmentFee;
import org.example.yiqispringboot.service.EquipmentFeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 设备收费标准Controller
 */
@RestController
@RequestMapping("/equipment/fee")
public class EquipmentFeeController {
    
    @Autowired
    private EquipmentFeeService equipmentFeeService;
    
    /**
     * 根据设备ID获取收费标准
     */
    @GetMapping("/equipment/{equipmentId}")
    public Result<List<EquipmentFee>> listByEquipment(@PathVariable Long equipmentId) {
        List<EquipmentFee> list = equipmentFeeService.listByEquipmentId(equipmentId);
        return Result.success(list);
    }
    
    /**
     * 计算预约费用
     */
    @GetMapping("/calculate")
    public Result<BigDecimal> calculateFee(
            @RequestParam Long equipmentId,
            @RequestParam String userType,
            @RequestParam Integer duration) {
        BigDecimal fee = equipmentFeeService.calculateFee(equipmentId, userType, duration);
        return Result.success(fee);
    }
    
    /**
     * 保存或更新收费标准
     */
    @PostMapping
    public Result<String> saveOrUpdate(@RequestBody EquipmentFee fee) {
        boolean success = equipmentFeeService.saveOrUpdateFee(fee);
        return success ? Result.success("保存成功") : Result.error("保存失败");
    }
    
    /**
     * 删除收费标准
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = equipmentFeeService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
    
    /**
     * 批量保存设备收费标准
     */
    @PostMapping("/batch/{equipmentId}")
    public Result<String> saveBatch(@PathVariable Long equipmentId, @RequestBody List<EquipmentFee> fees) {
        // 先删除该设备的所有收费标准
        equipmentFeeService.lambdaUpdate()
                .eq(EquipmentFee::getEquipmentId, equipmentId)
                .remove();
        
        // 设置设备ID并保存
        fees.forEach(fee -> {
            fee.setEquipmentId(equipmentId);
            fee.setIsActive(1);
        });
        
        boolean success = equipmentFeeService.saveBatch(fees);
        return success ? Result.success("保存成功") : Result.error("保存失败");
    }
}




