package org.example.yiqispringboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.EquipmentCategory;
import org.example.yiqispringboot.service.EquipmentCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 设备分类Controller
 */
@RestController
@RequestMapping("/equipment-category")
public class EquipmentCategoryController {
    
    @Autowired
    private EquipmentCategoryService categoryService;
    
    /**
     * 获取所有分类
     */
    @GetMapping("/list")
    public Result<List<EquipmentCategory>> list() {
        LambdaQueryWrapper<EquipmentCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(EquipmentCategory::getSortOrder);
        List<EquipmentCategory> list = categoryService.list(wrapper);
        return Result.success(list);
    }
    
    /**
     * 获取一级分类
     */
    @GetMapping("/top")
    public Result<List<EquipmentCategory>> getTopCategories() {
        LambdaQueryWrapper<EquipmentCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentCategory::getParentId, 0);
        wrapper.orderByAsc(EquipmentCategory::getSortOrder);
        List<EquipmentCategory> list = categoryService.list(wrapper);
        return Result.success(list);
    }
    
    /**
     * 根据父ID获取子分类
     */
    @GetMapping("/children/{parentId}")
    public Result<List<EquipmentCategory>> getChildren(@PathVariable Long parentId) {
        LambdaQueryWrapper<EquipmentCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentCategory::getParentId, parentId);
        wrapper.orderByAsc(EquipmentCategory::getSortOrder);
        List<EquipmentCategory> list = categoryService.list(wrapper);
        return Result.success(list);
    }
    
    /**
     * 添加分类
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody EquipmentCategory category) {
        boolean success = categoryService.save(category);
        return success ? Result.success("添加成功") : Result.error("添加失败");
    }
    
    /**
     * 更新分类
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody EquipmentCategory category) {
        boolean success = categoryService.updateById(category);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = categoryService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
}




