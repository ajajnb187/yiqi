package org.example.yiqispringboot.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.Equipment;
import org.example.yiqispringboot.entity.Favorite;
import org.example.yiqispringboot.service.EquipmentService;
import org.example.yiqispringboot.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 收藏Controller
 */
@RestController
@RequestMapping("/favorite")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    @Autowired
    private EquipmentService equipmentService;
    
    /**
     * 获取用户收藏列表（包含设备详细信息）
     */
    @GetMapping("/user/{userId}")
    public Result<List<Map<String, Object>>> getUserFavorites(@PathVariable Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.orderByDesc(Favorite::getCreateTime);
        List<Favorite> favoriteList = favoriteService.list(wrapper);
        
        // 组装包含设备信息的结果
        List<Map<String, Object>> result = new ArrayList<>();
        for (Favorite favorite : favoriteList) {
            Equipment equipment = equipmentService.getById(favorite.getEquipmentId());
            if (equipment != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", favorite.getId());
                map.put("userId", favorite.getUserId());
                map.put("equipmentId", favorite.getEquipmentId());
                map.put("equipmentName", equipment.getEquipmentName());
                map.put("equipmentCode", equipment.getEquipmentCode());
                map.put("images", equipment.getImages());
                map.put("categoryId", equipment.getCategoryId());
                map.put("status", equipment.getStatus());
                map.put("location", equipment.getLocation());
                map.put("createTime", favorite.getCreateTime());
                result.add(map);
            }
        }
        
        return Result.success(result);
    }
    
    /**
     * 添加收藏
     */
    @PostMapping("/add")
    public Result<String> add(@RequestParam Long userId, @RequestParam Long equipmentId) {
        // 检查是否已收藏
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getEquipmentId, equipmentId);
        if (favoriteService.count(wrapper) > 0) {
            return Result.error("已收藏该设备");
        }
        
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setEquipmentId(equipmentId);
        boolean success = favoriteService.save(favorite);
        return success ? Result.success("收藏成功") : Result.error("收藏失败");
    }
    
    /**
     * 取消收藏
     */
    @DeleteMapping("/remove")
    public Result<String> remove(@RequestParam Long userId, @RequestParam Long equipmentId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getEquipmentId, equipmentId);
        boolean success = favoriteService.remove(wrapper);
        return success ? Result.success("取消成功") : Result.error("取消失败");
    }
    
    /**
     * 检查是否已收藏
     */
    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Long userId, @RequestParam Long equipmentId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getEquipmentId, equipmentId);
        boolean isFavorite = favoriteService.count(wrapper) > 0;
        return Result.success(isFavorite);
    }
}




