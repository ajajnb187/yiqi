package org.example.yiqispringboot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.yiqispringboot.common.PageResult;
import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.Equipment;
import org.example.yiqispringboot.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 设备Controller
 */
@RestController
@RequestMapping("/equipment")
public class EquipmentController {
    
    @Autowired
    private EquipmentService equipmentService;
    
    /**
     * 分页查询设备
     */
    @GetMapping("/page")
    public Result<PageResult<Equipment>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String college) {
        
        IPage<Equipment> page = equipmentService.pageQuery(current, size, keyword, categoryId, status, college);
        PageResult<Equipment> pageResult = new PageResult<>(
                page.getTotal(),
                page.getRecords(),
                page.getCurrent(),
                page.getSize()
        );
        return Result.success(pageResult);
    }
    
    /**
     * 获取设备详情
     */
    @GetMapping("/{id}")
    public Result<Equipment> getDetail(@PathVariable Long id) {
        Equipment equipment = equipmentService.getDetail(id);
        if (equipment != null) {
            return Result.success(equipment);
        }
        return Result.error("设备不存在");
    }
    
    /**
     * 根据分类查询设备列表
     */
    @GetMapping("/category/{categoryId}")
    public Result<List<Equipment>> listByCategory(@PathVariable Long categoryId) {
        List<Equipment> list = equipmentService.listByCategory(categoryId);
        return Result.success(list);
    }
    
    /**
     * 搜索设备
     */
    @GetMapping("/search")
    public Result<List<Equipment>> search(@RequestParam String keyword) {
        List<Equipment> list = equipmentService.search(keyword);
        return Result.success(list);
    }
    
    /**
     * 添加设备
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody Equipment equipment) {
        boolean success = equipmentService.save(equipment);
        return success ? Result.success("添加成功") : Result.error("添加失败");
    }
    
    /**
     * 创建设备（RESTful风格）
     */
    @PostMapping
    public Result<String> create(@RequestBody Equipment equipment) {
        boolean success = equipmentService.save(equipment);
        return success ? Result.success("添加成功") : Result.error("添加失败");
    }
    
    /**
     * 更新设备
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody Equipment equipment) {
        boolean success = equipmentService.updateById(equipment);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 更新设备（RESTful风格）
     */
    @PutMapping("/{id}")
    public Result<String> updateById(@PathVariable Long id, @RequestBody Equipment equipment) {
        equipment.setId(id);
        boolean success = equipmentService.updateById(equipment);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 删除设备
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = equipmentService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
    
    /**
     * 更新设备状态
     */
    @PutMapping("/status")
    public Result<String> updateStatus(@RequestParam Long id,
                                       @RequestParam String status,
                                       @RequestParam(required = false) String reason) {
        try {
            boolean success = equipmentService.updateStatus(id, status, reason);
            return success ? Result.success("状态更新成功") : Result.error("状态更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
