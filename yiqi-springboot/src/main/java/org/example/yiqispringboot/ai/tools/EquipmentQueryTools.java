package org.example.yiqispringboot.ai.tools;

import java.util.List;
import java.util.stream.Collectors;

import org.example.yiqispringboot.entity.Equipment;
import org.example.yiqispringboot.service.EquipmentService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 设备查询工具类
 * 提供设备信息查询、搜索等功能给AI使用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EquipmentQueryTools {

    private final EquipmentService equipmentService;

    @Tool(description = "根据设备名称或关键词搜索设备，返回匹配的设备列表。可以搜索设备名称、型号、厂家等信息。")
    public String searchEquipment(
            @ToolParam(description = "搜索关键词，可以是设备名称、型号、厂家等") String keyword) {
        
        log.info("AI Tool Called: searchEquipment with keyword={}", keyword);
        
        List<Equipment> equipments = equipmentService.search(keyword);
        
        if (equipments.isEmpty()) {
            return "未找到匹配的设备，请尝试其他关键词。";
        }
        
        StringBuilder result = new StringBuilder("找到以下设备：\n\n");
        for (Equipment eq : equipments) {
            result.append(String.format("【设备ID：%d】\n", eq.getId()));
            result.append(String.format("设备名称：%s\n", eq.getEquipmentName()));
            result.append(String.format("设备型号：%s\n", eq.getModel() != null ? eq.getModel() : "未设置"));
            result.append(String.format("生产厂家：%s\n", eq.getManufacturer() != null ? eq.getManufacturer() : "未设置"));
            result.append(String.format("放置地点：%s\n", eq.getLocation() != null ? eq.getLocation() : "未设置"));
            result.append(String.format("设备状态：%s\n", getStatusText(eq.getStatus())));
            result.append(String.format("浏览次数：%d\n", eq.getViewCount() != null ? eq.getViewCount() : 0));
            result.append(String.format("预约次数：%d\n", eq.getReservationCount() != null ? eq.getReservationCount() : 0));
            result.append("\n");
        }
        
        return result.toString();
    }

    @Tool(description = "根据设备ID获取设备的详细信息，包括设备的所有属性和规格参数。")
    public String getEquipmentDetail(
            @ToolParam(description = "设备ID，必须是有效的数字") Long equipmentId) {
        
        log.info("AI Tool Called: getEquipmentDetail with equipmentId={}", equipmentId);
        
        Equipment equipment = equipmentService.getDetail(equipmentId);
        
        if (equipment == null) {
            return String.format("未找到ID为%d的设备，请检查设备ID是否正确。", equipmentId);
        }
        
        StringBuilder result = new StringBuilder("设备详细信息：\n\n");
        result.append(String.format("【设备ID：%d】\n", equipment.getId()));
        result.append(String.format("设备名称：%s\n", equipment.getEquipmentName()));
        result.append(String.format("设备编号：%s\n", equipment.getEquipmentCode() != null ? equipment.getEquipmentCode() : "未设置"));
        result.append(String.format("设备型号：%s\n", equipment.getModel() != null ? equipment.getModel() : "未设置"));
        result.append(String.format("生产厂家：%s\n", equipment.getManufacturer() != null ? equipment.getManufacturer() : "未设置"));
        result.append(String.format("制造国家：%s\n", equipment.getCountry() != null ? equipment.getCountry() : "未设置"));
        result.append(String.format("放置地点：%s\n", equipment.getLocation() != null ? equipment.getLocation() : "未设置"));
        result.append(String.format("所属学院：%s\n", equipment.getCollege() != null ? equipment.getCollege() : "未设置"));
        result.append(String.format("设备状态：%s\n", getStatusText(equipment.getStatus())));
        result.append(String.format("是否共享：%s\n", equipment.getIsShared() == 1 ? "是" : "否"));
        result.append(String.format("是否需要培训：%s\n", equipment.getNeedTraining() == 1 ? "是" : "否"));
        result.append(String.format("是否需要审批：%s\n", equipment.getNeedApproval() == 1 ? "是" : "否"));
        result.append(String.format("是否支持送样：%s\n", equipment.getSupportSample() == 1 ? "是" : "否"));
        
        if (equipment.getSpecifications() != null) {
            result.append(String.format("\n主要规格及技术指标：\n%s\n", equipment.getSpecifications()));
        }
        
        if (equipment.getFeatures() != null) {
            result.append(String.format("\n主要功能及特色：\n%s\n", equipment.getFeatures()));
        }
        
        result.append(String.format("\n使用统计：\n"));
        result.append(String.format("- 浏览次数：%d\n", equipment.getViewCount() != null ? equipment.getViewCount() : 0));
        result.append(String.format("- 预约次数：%d\n", equipment.getReservationCount() != null ? equipment.getReservationCount() : 0));
        result.append(String.format("- 累计使用时长：%d小时\n", equipment.getUsageTime() != null ? equipment.getUsageTime() : 0));
        
        if (equipment.getRating() != null) {
            result.append(String.format("- 平均评分：%.1f\n", equipment.getRating()));
        }
        
        return result.toString();
    }

    @Tool(description = "根据设备状态筛选设备列表。设备状态包括：AVAILABLE(可用)、IN_USE(使用中)、MAINTENANCE(维护中)、FAULT(故障)、OFFLINE(下线)。")
    public String listEquipmentByStatus(
            @ToolParam(description = "设备状态，可选值：AVAILABLE、IN_USE、MAINTENANCE、FAULT、OFFLINE") String status) {
        
        log.info("AI Tool Called: listEquipmentByStatus with status={}", status);
        
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getStatus, status);
        List<Equipment> equipments = equipmentService.list(wrapper);
        
        if (equipments.isEmpty()) {
            return String.format("当前没有状态为'%s'的设备。", getStatusText(status));
        }
        
        StringBuilder result = new StringBuilder(String.format("状态为'%s'的设备列表：\n\n", getStatusText(status)));
        for (Equipment eq : equipments) {
            result.append(String.format("- %s (ID:%d, 位置:%s)\n", 
                eq.getEquipmentName(), 
                eq.getId(), 
                eq.getLocation() != null ? eq.getLocation() : "未设置"));
        }
        
        return result.toString();
    }

    @Tool(description = "获取所有可用的设备列表，即状态为AVAILABLE的设备。")
    public String listAvailableEquipment() {
        log.info("AI Tool Called: listAvailableEquipment");
        return listEquipmentByStatus("AVAILABLE");
    }

    @Tool(description = "根据设备特征智能推荐合适的设备。可以根据需求、用途等进行匹配推荐。")
    public String recommendEquipment(
            @ToolParam(description = "用户的需求描述，例如需要什么功能、用途等") String requirements) {
        
        log.info("AI Tool Called: recommendEquipment with requirements={}", requirements);
        
        // 获取所有可用设备
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Equipment::getStatus, "AVAILABLE");
        wrapper.eq(Equipment::getIsShared, 1);
        List<Equipment> equipments = equipmentService.list(wrapper);
        
        if (equipments.isEmpty()) {
            return "当前没有可用的共享设备。";
        }
        
        // 简单的关键词匹配推荐
        String lowerRequirements = requirements.toLowerCase();
        List<Equipment> recommended = equipments.stream()
            .filter(eq -> {
                String searchText = (eq.getEquipmentName() + " " + 
                    (eq.getFeatures() != null ? eq.getFeatures() : "") + " " +
                    (eq.getSpecifications() != null ? eq.getSpecifications() : "")).toLowerCase();
                return searchText.contains(lowerRequirements);
            })
            .collect(Collectors.toList());
        
        if (recommended.isEmpty()) {
            // 如果没有匹配的，返回热门设备
            recommended = equipments.stream()
                .sorted((e1, e2) -> {
                    int score1 = (e1.getReservationCount() != null ? e1.getReservationCount() : 0) +
                                (e1.getViewCount() != null ? e1.getViewCount() : 0);
                    int score2 = (e2.getReservationCount() != null ? e2.getReservationCount() : 0) +
                                (e2.getViewCount() != null ? e2.getViewCount() : 0);
                    return Integer.compare(score2, score1);
                })
                .limit(5)
                .collect(Collectors.toList());
            
            StringBuilder result = new StringBuilder("未找到完全匹配的设备，以下是热门推荐设备：\n\n");
            for (Equipment eq : recommended) {
                result.append(formatEquipmentRecommendation(eq));
            }
            return result.toString();
        }
        
        StringBuilder result = new StringBuilder("根据您的需求，推荐以下设备：\n\n");
        for (Equipment eq : recommended) {
            result.append(formatEquipmentRecommendation(eq));
        }
        
        return result.toString();
    }

    private String formatEquipmentRecommendation(Equipment eq) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("【%s】(ID:%d)\n", eq.getEquipmentName(), eq.getId()));
        sb.append(String.format("  型号：%s\n", eq.getModel() != null ? eq.getModel() : "未设置"));
        sb.append(String.format("  位置：%s\n", eq.getLocation() != null ? eq.getLocation() : "未设置"));
        sb.append(String.format("  预约次数：%d次\n", eq.getReservationCount() != null ? eq.getReservationCount() : 0));
        
        if (eq.getRating() != null) {
            sb.append(String.format("  评分：%.1f\n", eq.getRating()));
        }
        
        if (eq.getNeedTraining() == 1) {
            sb.append("  ⚠️ 需要培训后使用\n");
        }
        if (eq.getNeedApproval() == 1) {
            sb.append("  ⚠️ 需要审批\n");
        }
        
        sb.append("\n");
        return sb.toString();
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
}
