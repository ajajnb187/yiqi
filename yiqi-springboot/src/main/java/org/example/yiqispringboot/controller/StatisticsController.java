package org.example.yiqispringboot.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.Equipment;
import org.example.yiqispringboot.entity.Reservation;
import org.example.yiqispringboot.entity.User;
import org.example.yiqispringboot.service.EquipmentService;
import org.example.yiqispringboot.service.ReservationService;
import org.example.yiqispringboot.service.StatisticsService;
import org.example.yiqispringboot.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 统计分析Controller
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    @Autowired
    private EquipmentService equipmentService;
    
    @Autowired
    private ReservationService reservationService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 获取平台概况统计
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> data = statisticsService.getOverview();
        return Result.success(data);
    }
    
    /**
     * 设备预约排行榜（使用Redis ZSet）
     */
    @GetMapping("/equipment-ranking")
    public Result<List<Map<String, Object>>> getEquipmentRanking(@RequestParam(defaultValue = "10") Integer limit) {
        // 从Redis获取排行榜
        Map<Long, Double> rankingMap = statisticsService.getEquipmentRankingWithScore(limit);
        
        // 补充设备详细信息
        List<Map<String, Object>> result = rankingMap.entrySet().stream().map(entry -> {
            Equipment equipment = equipmentService.getById(entry.getKey());
            if (equipment != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", equipment.getId());
                item.put("name", equipment.getEquipmentName());
                item.put("model", equipment.getModel());
                item.put("location", equipment.getLocation());
                item.put("views", equipment.getViewCount());
                item.put("reservations", equipment.getReservationCount());
                item.put("score", entry.getValue());
                // 计算使用率（假设满分100）
                item.put("usage", Math.min((entry.getValue() / 100) * 100, 100));
                return item;
            }
            return null;
        }).filter(item -> item != null).collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    /**
     * 同步排行榜数据到Redis
     */
    @PostMapping("/sync-ranking")
    public Result<String> syncRanking() {
        statisticsService.syncRankingData();
        return Result.success("排行榜数据同步成功");
    }
    
    /**
     * 设备使用率统计
     */
    @GetMapping("/equipment-usage")
    public Result<List<Map<String, Object>>> getEquipmentUsage() {
        List<Equipment> equipments = equipmentService.list();
        
        List<Map<String, Object>> result = equipments.stream().map(eq -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", eq.getId());
            item.put("name", eq.getEquipmentName());
            item.put("reservationCount", eq.getReservationCount());
            item.put("usageTime", eq.getUsageTime());
            item.put("viewCount", eq.getViewCount());
            return item;
        }).collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    /**
     * 预约状态统计
     */
    @GetMapping("/reservation-status")
    public Result<Map<String, Long>> getReservationStatus() {
        Map<String, Long> statusMap = statisticsService.getReservationStatusDistribution();
        return Result.success(statusMap);
    }
    
    /**
     * 设备状态分布
     */
    @GetMapping("/equipment-status")
    public Result<Map<String, Long>> getEquipmentStatus() {
        Map<String, Long> statusMap = statisticsService.getEquipmentStatusDistribution();
        return Result.success(statusMap);
    }
    
    /**
     * 预约趋势（支持自定义天数）
     */
    @GetMapping("/reservation-trend")
    public Result<List<Map<String, Object>>> getReservationTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        List<Map<String, Object>> trend = statisticsService.getReservationTrend(days);
        return Result.success(trend);
    }
    
    /**
     * 用户活跃度统计（使用Redis ZSet）
     */
    @GetMapping("/user-activity")
    public Result<List<Map<String, Object>>> getUserActivity(@RequestParam(defaultValue = "10") Integer limit) {
        // 从Redis获取用户活跃度排行
        Map<Long, Double> activityMap = statisticsService.getUserActivityRanking(limit);
        
        // 补充用户详细信息
        List<Map<String, Object>> result = activityMap.entrySet().stream().map(entry -> {
            User user = userService.getById(entry.getKey());
            if (user != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("userId", entry.getKey());
                item.put("userName", user.getRealName());
                item.put("reservationCount", entry.getValue().intValue());
                item.put("score", entry.getValue());
                return item;
            }
            return null;
        }).filter(item -> item != null).collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    /**
     * 获取最新预约列表
     */
    @GetMapping("/recent-reservations")
    public Result<List<Map<String, Object>>> getRecentReservations(@RequestParam(defaultValue = "10") Integer limit) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Reservation::getCreateTime);
        wrapper.last("LIMIT " + limit);
        List<Reservation> reservations = reservationService.list(wrapper);
        
        List<Map<String, Object>> result = reservations.stream().map(reservation -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", reservation.getId());
            item.put("status", reservation.getStatus());
            item.put("createTime", reservation.getCreateTime());
            
            // 获取用户信息
            User user = userService.getById(reservation.getUserId());
            item.put("userName", user != null ? user.getRealName() : "未知");
            
            // 获取设备信息
            Equipment equipment = equipmentService.getById(reservation.getEquipmentId());
            item.put("equipmentName", equipment != null ? equipment.getEquipmentName() : "未知");
            
            return item;
        }).collect(Collectors.toList());
        
        return Result.success(result);
    }
}




