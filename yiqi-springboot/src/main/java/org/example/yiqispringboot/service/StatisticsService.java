package org.example.yiqispringboot.service;

import java.util.List;
import java.util.Map;

/**
 * 统计服务接口
 */
public interface StatisticsService {
    
    /**
     * 增加设备预约次数到排行榜
     * @param equipmentId 设备ID
     * @param score 分数（预约次数）
     */
    void incrementEquipmentRanking(Long equipmentId, double score);
    
    /**
     * 获取设备排行榜
     * @param limit 获取前N名
     * @return 设备ID列表（按预约次数降序）
     */
    List<Long> getEquipmentRanking(int limit);
    
    /**
     * 获取设备排行榜带分数
     * @param limit 获取前N名
     * @return 设备ID和分数的Map
     */
    Map<Long, Double> getEquipmentRankingWithScore(int limit);
    
    /**
     * 获取设备排名
     * @param equipmentId 设备ID
     * @return 排名（从0开始）
     */
    Long getEquipmentRank(Long equipmentId);
    
    /**
     * 增加用户活跃度到排行榜
     * @param userId 用户ID
     * @param score 分数（预约次数）
     */
    void incrementUserActivity(Long userId, double score);
    
    /**
     * 获取用户活跃度排行榜
     * @param limit 获取前N名
     * @return 用户ID和分数的Map
     */
    Map<Long, Double> getUserActivityRanking(int limit);
    
    /**
     * 同步数据库数据到Redis排行榜
     */
    void syncRankingData();
    
    /**
     * 获取平台概况统计
     */
    Map<String, Object> getOverview();
    
    /**
     * 获取设备状态分布统计
     */
    Map<String, Long> getEquipmentStatusDistribution();
    
    /**
     * 获取预约趋势统计
     * @param days 天数
     */
    List<Map<String, Object>> getReservationTrend(int days);
    
    /**
     * 获取预约状态分布
     */
    Map<String, Long> getReservationStatusDistribution();
}
