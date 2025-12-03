package org.example.yiqispringboot.ai.tools;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.example.yiqispringboot.entity.Equipment;
import org.example.yiqispringboot.entity.Reservation;
import org.example.yiqispringboot.service.EquipmentService;
import org.example.yiqispringboot.service.ReservationService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 预约管理工具类
 * 提供预约查询、冲突检测、时段推荐等功能给AI使用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationTools {

    private final ReservationService reservationService;
    private final EquipmentService equipmentService;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Tool(description = "检查指定设备在某个时间段是否有预约冲突。用于判断设备是否可以在指定时间段内预约。")
    public String checkReservationConflict(
            @ToolParam(description = "设备ID") Long equipmentId,
            @ToolParam(description = "开始时间，格式：yyyy-MM-dd HH:mm，例如：2024-12-01 09:00") String startTimeStr,
            @ToolParam(description = "结束时间，格式：yyyy-MM-dd HH:mm，例如：2024-12-01 11:00") String endTimeStr) {
        
        log.info("AI Tool Called: checkReservationConflict with equipmentId={}, startTime={}, endTime={}", 
                equipmentId, startTimeStr, endTimeStr);
        
        try {
            LocalDateTime startTime = LocalDateTime.parse(startTimeStr, FORMATTER);
            LocalDateTime endTime = LocalDateTime.parse(endTimeStr, FORMATTER);
            
            // 检查设备是否存在
            Equipment equipment = equipmentService.getById(equipmentId);
            if (equipment == null) {
                return String.format("设备ID %d 不存在，请检查设备ID是否正确。", equipmentId);
            }
            
            // 检查设备状态
            if (!"AVAILABLE".equals(equipment.getStatus())) {
                return String.format("设备'%s'当前状态为'%s'，无法预约。", 
                    equipment.getEquipmentName(), getStatusText(equipment.getStatus()));
            }
            
            // 查询该时间段内的预约
            LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Reservation::getEquipmentId, equipmentId)
                   .in(Reservation::getStatus, "PENDING", "APPROVED", "IN_PROGRESS")
                   .and(w -> w
                       .le(Reservation::getStartTime, endTime)
                       .ge(Reservation::getEndTime, startTime)
                   );
            
            List<Reservation> conflicts = reservationService.list(wrapper);
            
            if (conflicts.isEmpty()) {
                return String.format("✓ 设备'%s'在 %s 至 %s 时间段可以预约，没有冲突。", 
                    equipment.getEquipmentName(), startTimeStr, endTimeStr);
            } else {
                StringBuilder result = new StringBuilder();
                result.append(String.format("✗ 设备'%s'在指定时间段有 %d 个预约冲突：\n\n", 
                    equipment.getEquipmentName(), conflicts.size()));
                
                for (Reservation res : conflicts) {
                    result.append(String.format("- 预约编号：%s\n", res.getReservationCode()));
                    result.append(String.format("  时间：%s 至 %s\n", 
                        res.getStartTime().format(FORMATTER), 
                        res.getEndTime().format(FORMATTER)));
                    result.append(String.format("  状态：%s\n\n", getReservationStatusText(res.getStatus())));
                }
                
                return result.toString();
            }
            
        } catch (Exception e) {
            log.error("检查预约冲突失败", e);
            return "检查预约冲突失败：" + e.getMessage();
        }
    }

    @Tool(description = "为指定设备推荐可用的预约时间段。会分析设备的预约情况，找出未来几天内的空闲时段。")
    public String recommendAvailableTimeSlots(
            @ToolParam(description = "设备ID") Long equipmentId,
            @ToolParam(description = "需要使用的小时数，例如：2表示需要2小时") int durationHours) {
        
        log.info("AI Tool Called: recommendAvailableTimeSlots with equipmentId={}, durationHours={}", 
                equipmentId, durationHours);
        
        try {
            // 检查设备是否存在
            Equipment equipment = equipmentService.getById(equipmentId);
            if (equipment == null) {
                return String.format("设备ID %d 不存在，请检查设备ID是否正确。", equipmentId);
            }
            
            // 获取未来7天的预约
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime futureTime = now.plusDays(7);
            
            LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Reservation::getEquipmentId, equipmentId)
                   .in(Reservation::getStatus, "PENDING", "APPROVED", "IN_PROGRESS")
                   .ge(Reservation::getStartTime, now)
                   .le(Reservation::getStartTime, futureTime)
                   .orderByAsc(Reservation::getStartTime);
            
            List<Reservation> reservations = reservationService.list(wrapper);
            
            StringBuilder result = new StringBuilder();
            result.append(String.format("设备'%s'未来7天的可用时段推荐（需要%d小时）：\n\n", 
                equipment.getEquipmentName(), durationHours));
            
            // 简单推荐：每天的工作时间段（9:00-17:00）
            int recommendCount = 0;
            for (int day = 0; day < 7 && recommendCount < 5; day++) {
                LocalDateTime checkDate = now.plusDays(day);
                LocalDateTime morningStart = checkDate.withHour(9).withMinute(0).withSecond(0);
                LocalDateTime morningEnd = morningStart.plusHours(durationHours);
                LocalDateTime afternoonStart = checkDate.withHour(14).withMinute(0).withSecond(0);
                LocalDateTime afternoonEnd = afternoonStart.plusHours(durationHours);
                
                // 检查上午时段
                if (morningEnd.getHour() <= 12 && !hasConflict(reservations, morningStart, morningEnd)) {
                    result.append(String.format("✓ %s %s - %s (上午)\n", 
                        checkDate.toLocalDate(),
                        morningStart.format(FORMATTER),
                        morningEnd.format(FORMATTER)));
                    recommendCount++;
                }
                
                // 检查下午时段
                if (afternoonEnd.getHour() <= 17 && !hasConflict(reservations, afternoonStart, afternoonEnd)) {
                    result.append(String.format("✓ %s %s - %s (下午)\n", 
                        checkDate.toLocalDate(),
                        afternoonStart.format(FORMATTER),
                        afternoonEnd.format(FORMATTER)));
                    recommendCount++;
                }
            }
            
            if (recommendCount == 0) {
                result.append("未找到合适的空闲时段，建议查看更长时间范围或缩短使用时长。\n");
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("推荐时间段失败", e);
            return "推荐时间段失败：" + e.getMessage();
        }
    }

    @Tool(description = "查询指定设备的预约记录，可以查看设备的历史预约和当前预约情况。")
    public String getEquipmentReservations(
            @ToolParam(description = "设备ID") Long equipmentId,
            @ToolParam(description = "查询范围，可选值：current(当前和未来), history(历史), all(全部)，默认为current") String scope) {
        
        log.info("AI Tool Called: getEquipmentReservations with equipmentId={}, scope={}", equipmentId, scope);
        
        try {
            Equipment equipment = equipmentService.getById(equipmentId);
            if (equipment == null) {
                return String.format("设备ID %d 不存在。", equipmentId);
            }
            
            LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Reservation::getEquipmentId, equipmentId);
            
            LocalDateTime now = LocalDateTime.now();
            
            if ("current".equals(scope)) {
                wrapper.ge(Reservation::getEndTime, now);
            } else if ("history".equals(scope)) {
                wrapper.lt(Reservation::getEndTime, now);
            }
            // "all" 不添加额外条件
            
            wrapper.orderByDesc(Reservation::getCreateTime);
            wrapper.last("LIMIT 20");
            
            List<Reservation> reservations = reservationService.list(wrapper);
            
            if (reservations.isEmpty()) {
                return String.format("设备'%s'没有符合条件的预约记录。", equipment.getEquipmentName());
            }
            
            StringBuilder result = new StringBuilder();
            result.append(String.format("设备'%s'的预约记录（最近20条）：\n\n", equipment.getEquipmentName()));
            
            for (Reservation res : reservations) {
                result.append(String.format("【预约编号：%s】\n", res.getReservationCode()));
                result.append(String.format("预约时间：%s - %s\n", 
                    res.getStartTime().format(FORMATTER), 
                    res.getEndTime().format(FORMATTER)));
                result.append(String.format("预约类型：%s\n", getReservationTypeText(res.getReservationType())));
                result.append(String.format("状态：%s\n", getReservationStatusText(res.getStatus())));
                result.append(String.format("使用目的：%s\n", res.getPurpose() != null ? res.getPurpose() : "未填写"));
                result.append("\n");
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("查询设备预约记录失败", e);
            return "查询设备预约记录失败：" + e.getMessage();
        }
    }

    @Tool(description = "获取用户的预约统计信息，包括预约次数、完成率等。")
    public String getUserReservationStats(
            @ToolParam(description = "用户ID") Long userId) {
        
        log.info("AI Tool Called: getUserReservationStats with userId={}", userId);
        
        try {
            LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Reservation::getUserId, userId);
            
            List<Reservation> allReservations = reservationService.list(wrapper);
            
            if (allReservations.isEmpty()) {
                return String.format("用户ID %d 没有预约记录。", userId);
            }
            
            long totalCount = allReservations.size();
            long completedCount = allReservations.stream()
                .filter(r -> "COMPLETED".equals(r.getStatus()))
                .count();
            long cancelledCount = allReservations.stream()
                .filter(r -> "CANCELLED".equals(r.getStatus()))
                .count();
            long rejectedCount = allReservations.stream()
                .filter(r -> "REJECTED".equals(r.getStatus()))
                .count();
            long inProgressCount = allReservations.stream()
                .filter(r -> "IN_PROGRESS".equals(r.getStatus()))
                .count();
            
            StringBuilder result = new StringBuilder("用户预约统计信息：\n\n");
            result.append(String.format("总预约次数：%d 次\n", totalCount));
            result.append(String.format("已完成：%d 次\n", completedCount));
            result.append(String.format("进行中：%d 次\n", inProgressCount));
            result.append(String.format("已取消：%d 次\n", cancelledCount));
            result.append(String.format("已拒绝：%d 次\n", rejectedCount));
            
            if (totalCount > 0) {
                double completionRate = (double) completedCount / totalCount * 100;
                result.append(String.format("\n完成率：%.1f%%\n", completionRate));
            }
            
            // 最常使用的设备
            var equipmentFrequency = allReservations.stream()
                .collect(Collectors.groupingBy(Reservation::getEquipmentId, Collectors.counting()));
            
            if (!equipmentFrequency.isEmpty()) {
                result.append("\n最常预约的设备：\n");
                equipmentFrequency.entrySet().stream()
                    .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                    .limit(5)
                    .forEach(entry -> {
                        Equipment eq = equipmentService.getById(entry.getKey());
                        if (eq != null) {
                            result.append(String.format("- %s：%d 次\n", eq.getEquipmentName(), entry.getValue()));
                        }
                    });
            }
            
            return result.toString();
            
        } catch (Exception e) {
            log.error("获取用户预约统计失败", e);
            return "获取用户预约统计失败：" + e.getMessage();
        }
    }

    private boolean hasConflict(List<Reservation> reservations, LocalDateTime start, LocalDateTime end) {
        return reservations.stream()
            .anyMatch(r -> !(r.getEndTime().isBefore(start) || r.getStartTime().isAfter(end)));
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

    private String getReservationTypeText(String type) {
        if (type == null) return "未知";
        switch (type) {
            case "SELF_SERVICE": return "自主使用";
            case "SAMPLE": return "送样";
            case "ASSISTED": return "辅助测试";
            default: return type;
        }
    }
}
