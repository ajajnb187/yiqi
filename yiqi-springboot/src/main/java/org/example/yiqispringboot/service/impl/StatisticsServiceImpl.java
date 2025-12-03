package org.example.yiqispringboot.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.example.yiqispringboot.entity.Equipment;
import org.example.yiqispringboot.entity.Reservation;
import org.example.yiqispringboot.service.EquipmentService;
import org.example.yiqispringboot.service.ReservationService;
import org.example.yiqispringboot.service.StatisticsService;
import org.example.yiqispringboot.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 统计服务实现类
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {
    
    private static final String EQUIPMENT_RANKING_KEY = "ranking:equipment";
    private static final String USER_ACTIVITY_KEY = "ranking:user";
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private EquipmentService equipmentService;
    
    @Autowired
    private ReservationService reservationService;
    
    @Autowired
    private UserService userService;
    
    @Override
    public void incrementEquipmentRanking(Long equipmentId, double score) {
        redisTemplate.opsForZSet().incrementScore(EQUIPMENT_RANKING_KEY, equipmentId.toString(), score);
    }
    
    @Override
    public List<Long> getEquipmentRanking(int limit) {
        // reverseRange: 从高到低排序
        Set<Object> topEquipments = redisTemplate.opsForZSet()
                .reverseRange(EQUIPMENT_RANKING_KEY, 0, limit - 1);
        
        if (topEquipments == null || topEquipments.isEmpty()) {
            return Collections.emptyList();
        }
        
        return topEquipments.stream()
                .map(obj -> Long.parseLong(obj.toString()))
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<Long, Double> getEquipmentRankingWithScore(int limit) {
        // reverseRangeWithScores: 获取排名和分数
        Set<ZSetOperations.TypedTuple<Object>> topEquipments = redisTemplate.opsForZSet()
                .reverseRangeWithScores(EQUIPMENT_RANKING_KEY, 0, limit - 1);
        
        if (topEquipments == null || topEquipments.isEmpty()) {
            return Collections.emptyMap();
        }
        
        Map<Long, Double> result = new LinkedHashMap<>();
        for (ZSetOperations.TypedTuple<Object> tuple : topEquipments) {
            if (tuple.getValue() != null && tuple.getScore() != null) {
                Long equipmentId = Long.parseLong(tuple.getValue().toString());
                result.put(equipmentId, tuple.getScore());
            }
        }
        return result;
    }
    
    @Override
    public Long getEquipmentRank(Long equipmentId) {
        // reverseRank: 获取排名（从0开始，分数从高到低）
        return redisTemplate.opsForZSet()
                .reverseRank(EQUIPMENT_RANKING_KEY, equipmentId.toString());
    }
    
    @Override
    public void incrementUserActivity(Long userId, double score) {
        redisTemplate.opsForZSet().incrementScore(USER_ACTIVITY_KEY, userId.toString(), score);
    }
    
    @Override
    public Map<Long, Double> getUserActivityRanking(int limit) {
        Set<ZSetOperations.TypedTuple<Object>> topUsers = redisTemplate.opsForZSet()
                .reverseRangeWithScores(USER_ACTIVITY_KEY, 0, limit - 1);
        
        if (topUsers == null || topUsers.isEmpty()) {
            return Collections.emptyMap();
        }
        
        Map<Long, Double> result = new LinkedHashMap<>();
        for (ZSetOperations.TypedTuple<Object> tuple : topUsers) {
            if (tuple.getValue() != null && tuple.getScore() != null) {
                Long userId = Long.parseLong(tuple.getValue().toString());
                result.put(userId, tuple.getScore());
            }
        }
        return result;
    }
    
    @Override
    public void syncRankingData() {
        // 从数据库同步设备排行榜数据到Redis
        List<Equipment> equipments = equipmentService.list();
        for (Equipment equipment : equipments) {
            if (equipment.getReservationCount() != null && equipment.getReservationCount() > 0) {
                redisTemplate.opsForZSet().add(
                        EQUIPMENT_RANKING_KEY, 
                        equipment.getId().toString(), 
                        equipment.getReservationCount()
                );
            }
        }
        
        // 从数据库同步用户活跃度数据到Redis
        List<Reservation> reservations = reservationService.list();
        Map<Long, Long> userReservationCount = reservations.stream()
                .collect(Collectors.groupingBy(Reservation::getUserId, Collectors.counting()));
        
        for (Map.Entry<Long, Long> entry : userReservationCount.entrySet()) {
            redisTemplate.opsForZSet().add(
                    USER_ACTIVITY_KEY, 
                    entry.getKey().toString(), 
                    entry.getValue()
            );
        }
    }
    
    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> data = new HashMap<>();
        
        // 设备总数
        long equipmentCount = equipmentService.count();
        data.put("equipmentCount", equipmentCount);
        
        // 可用设备数
        LambdaQueryWrapper<Equipment> equipmentWrapper = new LambdaQueryWrapper<>();
        equipmentWrapper.eq(Equipment::getStatus, "AVAILABLE");
        long availableCount = equipmentService.count(equipmentWrapper);
        data.put("availableCount", availableCount);
        
        // 今日预约数（只统计审核通过的）
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        LambdaQueryWrapper<Reservation> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.between(Reservation::getStartTime, todayStart, todayEnd)
                .eq(Reservation::getStatus, "APPROVED");
        long todayReservationCount = reservationService.count(todayWrapper);
        data.put("reservationCount", todayReservationCount);
        
        // 注册用户数
        long userCount = userService.count();
        data.put("userCount", userCount);
        
        // 总预约数
        long totalReservationCount = reservationService.count();
        data.put("totalReservationCount", totalReservationCount);
        
        // 待审核预约数
        LambdaQueryWrapper<Reservation> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Reservation::getStatus, "PENDING");
        long pendingCount = reservationService.count(pendingWrapper);
        data.put("pendingReservationCount", pendingCount);
        
        // 维护中设备数
        LambdaQueryWrapper<Equipment> maintenanceWrapper = new LambdaQueryWrapper<>();
        maintenanceWrapper.eq(Equipment::getStatus, "MAINTENANCE");
        long maintenanceCount = equipmentService.count(maintenanceWrapper);
        data.put("maintenanceEquipmentCount", maintenanceCount);
        
        return data;
    }
    
    @Override
    public Map<String, Long> getEquipmentStatusDistribution() {
        List<Equipment> equipments = equipmentService.list();
        return equipments.stream()
                .collect(Collectors.groupingBy(Equipment::getStatus, Collectors.counting()));
    }
    
    @Override
    public List<Map<String, Object>> getReservationTrend(int days) {
        List<Map<String, Object>> trend = new ArrayList<>();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = start.plusDays(1);
            
            LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
            wrapper.between(Reservation::getCreateTime, start, end);
            long count = reservationService.count(wrapper);
            
            Map<String, Object> item = new HashMap<>();
            item.put("date", date.toString());
            item.put("count", count);
            trend.add(item);
        }
        
        return trend;
    }
    
    @Override
    public Map<String, Long> getReservationStatusDistribution() {
        List<Reservation> allReservations = reservationService.list();
        return allReservations.stream()
                .collect(Collectors.groupingBy(Reservation::getStatus, Collectors.counting()));
    }
}
