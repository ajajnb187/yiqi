package org.example.yiqispringboot.ai.tools;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.example.yiqispringboot.entity.Equipment;
import org.example.yiqispringboot.entity.Reservation;
import org.example.yiqispringboot.entity.User;
import org.example.yiqispringboot.mapper.EquipmentMapper;
import org.example.yiqispringboot.mapper.ReservationMapper;
import org.example.yiqispringboot.mapper.UserMapper;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据库查询工具类
 * 提供灵活的数据库查询和统计分析功能
 * 注意：此工具仅用于查询操作，不执行任何修改操作
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseQueryTools {

    private final EquipmentMapper equipmentMapper;
    private final ReservationMapper reservationMapper;
    private final UserMapper userMapper;

    @Tool(description = "统计各种设备状态的数量分布，包括可用、使用中、维护中、故障、下线等状态的设备数量。")
    public String getEquipmentStatusDistribution() {
        log.info("AI Tool Called: getEquipmentStatusDistribution");
        
        try {
            QueryWrapper<Equipment> wrapper = new QueryWrapper<>();
            wrapper.select("status, COUNT(*) as count")
                   .groupBy("status");
            
            List<Map<String, Object>> results = equipmentMapper.selectMaps(wrapper);
            
            if (results.isEmpty()) {
                return "暂无设备数据。";
            }
            
            StringBuilder result = new StringBuilder("设备状态分布统计：\n\n");
            int total = 0;
            
            for (Map<String, Object> row : results) {
                String status = (String) row.get("status");
                Long count = (Long) row.get("count");
                total += count.intValue();
                result.append(String.format("- %s：%d 台\n", getStatusText(status), count));
            }
            
            result.append(String.format("\n总计：%d 台设备\n", total));
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("统计设备状态分布失败", e);
            return "统计设备状态分布失败：" + e.getMessage();
        }
    }

    @Tool(description = "统计预约状态的分布情况，包括待审核、已通过、已拒绝、已取消、进行中、已完成等状态。")
    public String getReservationStatusDistribution() {
        log.info("AI Tool Called: getReservationStatusDistribution");
        
        try {
            QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
            wrapper.select("status, COUNT(*) as count")
                   .groupBy("status");
            
            List<Map<String, Object>> results = reservationMapper.selectMaps(wrapper);
            
            if (results.isEmpty()) {
                return "暂无预约数据。";
            }
            
            StringBuilder result = new StringBuilder("预约状态分布统计：\n\n");
            int total = 0;
            
            for (Map<String, Object> row : results) {
                String status = (String) row.get("status");
                Long count = (Long) row.get("count");
                total += count.intValue();
                result.append(String.format("- %s：%d 个\n", getReservationStatusText(status), count));
            }
            
            result.append(String.format("\n总计：%d 个预约\n", total));
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("统计预约状态分布失败", e);
            return "统计预约状态分布失败：" + e.getMessage();
        }
    }

    @Tool(description = "统计指定时间段内的预约趋势，可以查看每天的预约数量变化。")
    public String getReservationTrend(
            @ToolParam(description = "统计天数，例如：7表示最近7天") int days) {
        
        log.info("AI Tool Called: getReservationTrend with days={}", days);
        
        try {
            LocalDateTime startDate = LocalDateTime.now().minusDays(days);
            
            QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
            wrapper.select("DATE(create_time) as date, COUNT(*) as count")
                   .ge("create_time", startDate)
                   .groupBy("DATE(create_time)")
                   .orderByAsc("DATE(create_time)");
            
            List<Map<String, Object>> results = reservationMapper.selectMaps(wrapper);
            
            if (results.isEmpty()) {
                return String.format("最近%d天没有预约数据。", days);
            }
            
            StringBuilder result = new StringBuilder(String.format("最近%d天预约趋势：\n\n", days));
            
            for (Map<String, Object> row : results) {
                Object date = row.get("date");
                Long count = (Long) row.get("count");
                result.append(String.format("%s：%d 个预约\n", date, count));
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("统计预约趋势失败", e);
            return "统计预约趋势失败：" + e.getMessage();
        }
    }

    @Tool(description = "获取设备使用率排行榜，按预约次数排序显示最受欢迎的设备。")
    public String getTopUsedEquipment(
            @ToolParam(description = "排行榜数量，例如：10表示前10名") int limit) {
        
        log.info("AI Tool Called: getTopUsedEquipment with limit={}", limit);
        
        try {
            QueryWrapper<Equipment> wrapper = new QueryWrapper<>();
            wrapper.orderByDesc("reservation_count")
                   .last("LIMIT " + limit);
            
            List<Equipment> equipments = equipmentMapper.selectList(wrapper);
            
            if (equipments.isEmpty()) {
                return "暂无设备使用数据。";
            }
            
            StringBuilder result = new StringBuilder(String.format("设备使用率排行榜（前%d名）：\n\n", limit));
            
            int rank = 1;
            for (Equipment eq : equipments) {
                result.append(String.format("【第%d名】%s\n", rank++, eq.getEquipmentName()));
                result.append(String.format("  预约次数：%d 次\n", 
                    eq.getReservationCount() != null ? eq.getReservationCount() : 0));
                result.append(String.format("  浏览次数：%d 次\n", 
                    eq.getViewCount() != null ? eq.getViewCount() : 0));
                result.append(String.format("  使用时长：%d 小时\n", 
                    eq.getUsageTime() != null ? eq.getUsageTime() : 0));
                if (eq.getRating() != null) {
                    result.append(String.format("  平均评分：%.1f\n", eq.getRating()));
                }
                result.append("\n");
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("获取设备使用排行失败", e);
            return "获取设备使用排行失败：" + e.getMessage();
        }
    }

    @Tool(description = "按学院统计设备分布情况，查看各学院拥有的设备数量。")
    public String getEquipmentDistributionByCollege() {
        log.info("AI Tool Called: getEquipmentDistributionByCollege");
        
        try {
            QueryWrapper<Equipment> wrapper = new QueryWrapper<>();
            wrapper.select("college, COUNT(*) as count")
                   .isNotNull("college")
                   .ne("college", "")
                   .groupBy("college")
                   .orderByDesc("count");
            
            List<Map<String, Object>> results = equipmentMapper.selectMaps(wrapper);
            
            if (results.isEmpty()) {
                return "暂无设备学院分布数据。";
            }
            
            StringBuilder result = new StringBuilder("设备按学院分布统计：\n\n");
            int total = 0;
            
            for (Map<String, Object> row : results) {
                String college = (String) row.get("college");
                Long count = (Long) row.get("count");
                total += count.intValue();
                result.append(String.format("- %s：%d 台\n", college, count));
            }
            
            result.append(String.format("\n总计：%d 台设备\n", total));
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("统计设备学院分布失败", e);
            return "统计设备学院分布失败：" + e.getMessage();
        }
    }

    @Tool(description = "统计用户活跃度，显示预约次数最多的用户排行。")
    public String getTopActiveUsers(
            @ToolParam(description = "排行榜数量，例如：10表示前10名") int limit) {
        
        log.info("AI Tool Called: getTopActiveUsers with limit={}", limit);
        
        try {
            QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
            wrapper.select("user_id, COUNT(*) as count")
                   .groupBy("user_id")
                   .orderByDesc("count")
                   .last("LIMIT " + limit);
            
            List<Map<String, Object>> results = reservationMapper.selectMaps(wrapper);
            
            if (results.isEmpty()) {
                return "暂无用户活跃度数据。";
            }
            
            StringBuilder result = new StringBuilder(String.format("用户活跃度排行榜（前%d名）：\n\n", limit));
            
            int rank = 1;
            for (Map<String, Object> row : results) {
                Long userId = (Long) row.get("user_id");
                Long count = (Long) row.get("count");
                
                User user = userMapper.selectById(userId);
                String userName = user != null ? user.getRealName() : "未知用户";
                
                result.append(String.format("【第%d名】%s (ID:%d)\n", rank++, userName, userId));
                result.append(String.format("  预约次数：%d 次\n\n", count));
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("统计用户活跃度失败", e);
            return "统计用户活跃度失败：" + e.getMessage();
        }
    }

    @Tool(description = "获取平台的整体运营数据概览，包括设备总数、预约总数、用户总数等关键指标。")
    public String getPlatformOverview() {
        log.info("AI Tool Called: getPlatformOverview");
        
        try {
            // 统计设备数据
            QueryWrapper<Equipment> eqWrapper = new QueryWrapper<>();
            long totalEquipment = equipmentMapper.selectCount(eqWrapper);
            
            eqWrapper.clear();
            eqWrapper.eq("status", "AVAILABLE");
            long availableEquipment = equipmentMapper.selectCount(eqWrapper);
            
            // 统计预约数据
            QueryWrapper<Reservation> resWrapper = new QueryWrapper<>();
            long totalReservations = reservationMapper.selectCount(resWrapper);
            
            resWrapper.clear();
            resWrapper.eq("status", "COMPLETED");
            long completedReservations = reservationMapper.selectCount(resWrapper);
            
            resWrapper.clear();
            resWrapper.eq("status", "IN_PROGRESS");
            long inProgressReservations = reservationMapper.selectCount(resWrapper);
            
            // 统计用户数据
            QueryWrapper<User> userWrapper = new QueryWrapper<>();
            long totalUsers = userMapper.selectCount(userWrapper);
            
            // 今日新增预约
            LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            resWrapper.clear();
            resWrapper.ge("create_time", today);
            long todayReservations = reservationMapper.selectCount(resWrapper);
            
            StringBuilder result = new StringBuilder("平台运营数据概览：\n\n");
            result.append("【设备统计】\n");
            result.append(String.format("  总设备数：%d 台\n", totalEquipment));
            result.append(String.format("  可用设备：%d 台\n", availableEquipment));
            result.append(String.format("  可用率：%.1f%%\n\n", 
                totalEquipment > 0 ? (double) availableEquipment / totalEquipment * 100 : 0));
            
            result.append("【预约统计】\n");
            result.append(String.format("  总预约数：%d 个\n", totalReservations));
            result.append(String.format("  已完成：%d 个\n", completedReservations));
            result.append(String.format("  进行中：%d 个\n", inProgressReservations));
            result.append(String.format("  今日新增：%d 个\n", todayReservations));
            result.append(String.format("  完成率：%.1f%%\n\n", 
                totalReservations > 0 ? (double) completedReservations / totalReservations * 100 : 0));
            
            result.append("【用户统计】\n");
            result.append(String.format("  注册用户：%d 人\n", totalUsers));
            if (totalUsers > 0 && totalReservations > 0) {
                result.append(String.format("  人均预约：%.1f 次\n", (double) totalReservations / totalUsers));
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("获取平台概览数据失败", e);
            return "获取平台概览数据失败：" + e.getMessage();
        }
    }

    private String getStatusText(String status) {
        if (status == null) return "未知";
        switch (status) {
            case "AVAILABLE": return "可用";
            case "IN_USE": return "使用中";
            case "MAINTENANCE": return "维护中";
            case "FAULT": return "故障";
            case "OFFLINE": return "下线";
            default: return status;
        }
    }

    private String getReservationStatusText(String status) {
        if (status == null) return "未知";
        switch (status) {
            case "PENDING": return "待审核";
            case "APPROVED": return "已通过";
            case "REJECTED": return "已拒绝";
            case "CANCELLED": return "已取消";
            case "IN_PROGRESS": return "进行中";
            case "COMPLETED": return "已完成";
            case "OVERTIME": return "超时";
            case "EARLY_FINISH": return "提前结束";
            default: return status;
        }
    }
}
