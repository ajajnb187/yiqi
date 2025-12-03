package org.example.yiqispringboot.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.example.yiqispringboot.entity.Equipment;
import org.example.yiqispringboot.entity.Reservation;
import org.example.yiqispringboot.entity.User;
import org.example.yiqispringboot.mapper.ReservationMapper;
import org.example.yiqispringboot.service.EquipmentService;
import org.example.yiqispringboot.service.ReservationService;
import org.example.yiqispringboot.service.UserService;
import org.example.yiqispringboot.vo.ReservationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import cn.hutool.core.bean.BeanUtil;

/**
 * 预约Service实现
 */
@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {
    
    @Autowired
    private EquipmentService equipmentService;
    
    @Autowired
    private UserService userService;
    
    @Override
    public IPage<ReservationVO> pageQuery(Integer current, Integer size, Long userId, Long equipmentId, String status) {
        Page<Reservation> page = new Page<>(current, size);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        
        if (userId != null) {
            wrapper.eq(Reservation::getUserId, userId);
        }
        
        if (equipmentId != null) {
            wrapper.eq(Reservation::getEquipmentId, equipmentId);
        }
        
        if (status != null && !status.trim().isEmpty()) {
            wrapper.eq(Reservation::getStatus, status);
        }
        
        wrapper.orderByDesc(Reservation::getCreateTime);
        
        IPage<Reservation> reservationPage = this.page(page, wrapper);
        
        // 转换为VO对象，关联查询用户和设备信息
        Page<ReservationVO> voPage = new Page<>(reservationPage.getCurrent(), reservationPage.getSize(), reservationPage.getTotal());
        List<ReservationVO> voList = reservationPage.getRecords().stream().map(reservation -> {
            ReservationVO vo = new ReservationVO();
            BeanUtil.copyProperties(reservation, vo);
            
            // 查询用户信息
            if (reservation.getUserId() != null) {
                User user = userService.getById(reservation.getUserId());
                if (user != null) {
                    vo.setUserName(user.getUsername());
                    vo.setRealName(user.getRealName());
                    vo.setUserIdentity(getIdentityText(user.getIdentityType()));
                    vo.setCollege(user.getCollege());
                }
            }
            
            // 查询设备信息
            if (reservation.getEquipmentId() != null) {
                Equipment equipment = equipmentService.getById(reservation.getEquipmentId());
                if (equipment != null) {
                    vo.setEquipmentName(equipment.getEquipmentName());
                    vo.setEquipmentModel(equipment.getModel());
                    vo.setLocation(equipment.getLocation());
                    vo.setEquipmentImage(equipment.getImages());
                }
            }
            
            return vo;
        }).collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return voPage;
    }
    
    /**
     * 获取身份类型文本
     */
    private String getIdentityText(String identityType) {
        if (identityType == null) {
            return "未知";
        }
        switch (identityType) {
            case "TEACHER": return "教师";
            case "STUDENT": return "学生";
            case "RESEARCHER": return "科研人员";
            case "EXTERNAL": return "外部用户";
            default: return identityType;
        }
    }
    
    @Override
    @Transactional
    public Reservation createReservation(Reservation reservation) {
        // 将时间截断到分钟（去掉秒和纳秒）
        if (reservation.getStartTime() != null) {
            reservation.setStartTime(reservation.getStartTime().withSecond(0).withNano(0));
        }
        if (reservation.getEndTime() != null) {
            reservation.setEndTime(reservation.getEndTime().withSecond(0).withNano(0));
        }
        
        // 检查时间冲突
        if (checkTimeConflict(reservation.getEquipmentId(), 
                reservation.getStartTime().toString(), 
                reservation.getEndTime().toString(), null)) {
            throw new RuntimeException("预约时间冲突，请选择其他时间段");
        }
        
        // 生成预约编号
        String code = "R" + System.currentTimeMillis();
        reservation.setReservationCode(code);
        reservation.setStatus("PENDING");
        reservation.setIsPaid(0);
        reservation.setIsLate(0);
        reservation.setIsEarlyLeave(0);
        reservation.setIsOvertime(0);
        reservation.setIsReviewed(0);
        
        this.save(reservation);
        
        // 增加设备预约次数
        equipmentService.increaseReservationCount(reservation.getEquipmentId());
        
        return reservation;
    }
    
    @Override
    @Transactional
    public boolean approveReservation(Long id, Long approverId, String opinion, boolean approved) {
        Reservation reservation = this.getById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new RuntimeException("预约状态不是待审核");
        }
        
        reservation.setStatus(approved ? "APPROVED" : "REJECTED");
        reservation.setApproverId(approverId);
        reservation.setApprovalOpinion(opinion);
        reservation.setApprovalTime(LocalDateTime.now());
        
        return this.updateById(reservation);
    }
    
    @Override
    public boolean cancelReservation(Long id, Long userId) {
        Reservation reservation = this.getById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        if (!reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权取消该预约");
        }
        
        if ("COMPLETED".equals(reservation.getStatus()) || 
            "CANCELLED".equals(reservation.getStatus())) {
            throw new RuntimeException("预约已完成或已取消");
        }
        
        reservation.setStatus("CANCELLED");
        return this.updateById(reservation);
    }
    
    @Override
    public boolean startUsing(Long id) {
        Reservation reservation = this.getById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        if (!"APPROVED".equals(reservation.getStatus())) {
            throw new RuntimeException("预约未通过审核");
        }
        
        reservation.setStatus("IN_PROGRESS");
        reservation.setActualStartTime(LocalDateTime.now());
        
        // 检查是否迟到
        if (reservation.getActualStartTime().isAfter(reservation.getStartTime().plusMinutes(15))) {
            reservation.setIsLate(1);
        }
        
        return this.updateById(reservation);
    }
    
    @Override
    @Transactional
    public boolean finishUsing(Long id) {
        Reservation reservation = this.getById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        if (!"IN_PROGRESS".equals(reservation.getStatus())) {
            throw new RuntimeException("预约未在使用中");
        }
        
        LocalDateTime now = LocalDateTime.now();
        reservation.setStatus("COMPLETED");
        reservation.setActualEndTime(now);
        
        // 计算实际使用时长（分钟）
        long duration = java.time.Duration.between(reservation.getActualStartTime(), now).toMinutes();
        reservation.setActualDuration((int) duration);
        
        // 检查是否早退
        if (now.isBefore(reservation.getEndTime().minusMinutes(15))) {
            reservation.setIsEarlyLeave(1);
        }
        
        // 检查是否超时
        if (now.isAfter(reservation.getEndTime().plusMinutes(30))) {
            reservation.setIsOvertime(1);
        }
        
        // 增加设备使用时长（小时）
        int hours = (int) Math.ceil(duration / 60.0);
        equipmentService.increaseUsageTime(reservation.getEquipmentId(), hours);
        
        return this.updateById(reservation);
    }
    
    @Override
    public List<Reservation> getUserReservations(Long userId) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getUserId, userId);
        wrapper.orderByDesc(Reservation::getCreateTime);
        return this.list(wrapper);
    }
    
    @Override
    public List<Reservation> getEquipmentReservations(Long equipmentId) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getEquipmentId, equipmentId);
        wrapper.orderByDesc(Reservation::getStartTime);
        return this.list(wrapper);
    }
    
    @Override
    public boolean checkTimeConflict(Long equipmentId, String startTime, String endTime, Long excludeId) {
        // 支持多种日期时间格式
        LocalDateTime start = parseDateTime(startTime);
        LocalDateTime end = parseDateTime(endTime);
        
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getEquipmentId, equipmentId);
        wrapper.in(Reservation::getStatus, "PENDING", "APPROVED", "IN_PROGRESS");
        
        if (excludeId != null) {
            wrapper.ne(Reservation::getId, excludeId);
        }
        
        wrapper.and(w -> w
            .between(Reservation::getStartTime, start, end)
            .or()
            .between(Reservation::getEndTime, start, end)
            .or()
            .and(w2 -> w2.le(Reservation::getStartTime, start).ge(Reservation::getEndTime, end))
        );
        
        return this.count(wrapper) > 0;
    }
    
    @Override
    public List<java.util.Map<String, String>> getOccupiedTimesByDate(Long equipmentId, String date) {
        // 将日期字符串转换为当天的开始和结束时间
        LocalDate localDate = LocalDate.parse(date);
        LocalDateTime dayStart = localDate.atStartOfDay();
        LocalDateTime dayEnd = localDate.plusDays(1).atStartOfDay();
        
        // 查询当天所有已审核通过的预约
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getEquipmentId, equipmentId);
        wrapper.eq(Reservation::getStatus, "APPROVED");
        wrapper.between(Reservation::getStartTime, dayStart, dayEnd);
        wrapper.orderByAsc(Reservation::getStartTime);
        
        List<Reservation> reservations = this.list(wrapper);
        
        // 转换为前端需要的格式
        List<java.util.Map<String, String>> result = new java.util.ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        for (Reservation reservation : reservations) {
            java.util.Map<String, String> timeSlot = new java.util.HashMap<>();
            timeSlot.put("startTime", reservation.getStartTime().format(timeFormatter));
            timeSlot.put("endTime", reservation.getEndTime().format(timeFormatter));
            result.add(timeSlot);
        }
        
        return result;
    }
    
    @Override
    public List<java.util.Map<String, Object>> getOccupiedTimesByRange(Long equipmentId, Integer days) {
        // 计算日期范围
        LocalDate today = LocalDate.now();
        LocalDateTime rangeStart = today.atStartOfDay();
        LocalDateTime rangeEnd = today.plusDays(days).atStartOfDay();
        
        // 查询范围内所有已审核通过的预约
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getEquipmentId, equipmentId);
        wrapper.eq(Reservation::getStatus, "APPROVED");
        wrapper.between(Reservation::getStartTime, rangeStart, rangeEnd);
        wrapper.orderByAsc(Reservation::getStartTime);
        
        List<Reservation> reservations = this.list(wrapper);
        
        // 按日期分组，转换为前端需要的格式
        List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        for (Reservation reservation : reservations) {
            java.util.Map<String, Object> item = new java.util.HashMap<>();
            item.put("date", reservation.getStartTime().format(dateFormatter));
            item.put("startTime", reservation.getStartTime().format(timeFormatter));
            item.put("endTime", reservation.getEndTime().format(timeFormatter));
            item.put("reservationId", reservation.getId());
            result.add(item);
        }
        
        return result;
    }
    
    /**
     * 解析日期时间字符串，支持多种格式，并截断到分钟
     */
    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            throw new RuntimeException("日期时间不能为空");
        }
        
        // 尝试多种格式（优先匹配不含秒的格式）
        DateTimeFormatter[] formatters = {
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
        };
        
        for (DateTimeFormatter formatter : formatters) {
            try {
                LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr, formatter);
                // 截断到分钟（去掉秒和纳秒）
                return dateTime.withSecond(0).withNano(0);
            } catch (Exception e) {
                // 继续尝试下一个格式
            }
        }
        
        throw new RuntimeException("无法解析日期时间格式: " + dateTimeStr);
    }
}




