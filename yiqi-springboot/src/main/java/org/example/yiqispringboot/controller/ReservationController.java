package org.example.yiqispringboot.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.yiqispringboot.common.PageResult;
import org.example.yiqispringboot.common.Result;
import org.example.yiqispringboot.entity.Reservation;
import org.example.yiqispringboot.service.ReservationService;
import org.example.yiqispringboot.vo.ReservationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预约Controller
 */
@RestController
@RequestMapping("/reservation")
public class ReservationController {
    
    @Autowired
    private ReservationService reservationService;
    
    /**
     * 分页查询预约（返回VO包含关联信息）
     * 管理员可查看所有，普通用户只能查看自己的
     */
    @GetMapping("/page")
    public Result<PageResult<ReservationVO>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(required = false) String status) {
        
        IPage<ReservationVO> page = reservationService.pageQuery(current, size, userId, equipmentId, status);
        PageResult<ReservationVO> pageResult = new PageResult<>(
                page.getTotal(),
                page.getRecords(),
                page.getCurrent(),
                page.getSize()
        );
        return Result.success(pageResult);
    }
    
    /**
     * 获取预约详情
     */
    @GetMapping("/{id}")
    public Result<Reservation> getDetail(@PathVariable Long id) {
        Reservation reservation = reservationService.getById(id);
        if (reservation != null) {
            return Result.success(reservation);
        }
        return Result.error("预约不存在");
    }
    
    /**
     * 创建预约
     */
    @PostMapping("/create")
    public Result<Reservation> create(@RequestBody Reservation reservation) {
        try {
            // 打印接收到的数据，用于调试
            System.out.println("==================== 收到预约请求 ====================");
            System.out.println("  equipmentId: " + reservation.getEquipmentId());
            System.out.println("  userId: " + reservation.getUserId());
            System.out.println("  reservationType: " + reservation.getReservationType());
            System.out.println("  startTime: " + reservation.getStartTime());
            System.out.println("  endTime: " + reservation.getEndTime());
            System.out.println("  purpose: " + reservation.getPurpose());
            System.out.println("  fee: " + reservation.getFee());
            System.out.println("===================================================");
            
            // 验证必填字段
            if (reservation.getEquipmentId() == null) {
                return Result.error("设备ID不能为空");
            }
            if (reservation.getUserId() == null) {
                return Result.error("用户ID不能为空");
            }
            if (reservation.getStartTime() == null) {
                return Result.error("开始时间不能为空");
            }
            if (reservation.getEndTime() == null) {
                return Result.error("结束时间不能为空");
            }
            
            Reservation result = reservationService.createReservation(reservation);
            return Result.success("预约成功", result);
        } catch (Exception e) {
            System.err.println("==================== 预约失败 ====================");
            e.printStackTrace();  // 打印完整异常栈
            System.err.println("================================================");
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 审核预约（管理员）
     */
    @SaCheckRole(value = {"SUPER_ADMIN", "EQUIPMENT_ADMIN"}, mode = SaMode.OR)
    @PutMapping("/approve")
    public Result<String> approve(@RequestParam Long id,
                                  @RequestParam Long approverId,
                                  @RequestParam String opinion,
                                  @RequestParam boolean approved) {
        try {
            boolean success = reservationService.approveReservation(id, approverId, opinion, approved);
            return success ? Result.success(approved ? "审核通过" : "审核拒绝") : Result.error("审核失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 取消预约
     */
    @PutMapping("/cancel")
    public Result<String> cancel(@RequestParam Long id, @RequestParam Long userId) {
        try {
            boolean success = reservationService.cancelReservation(id, userId);
            return success ? Result.success("取消成功") : Result.error("取消失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 开始使用
     */
    @PutMapping("/start/{id}")
    public Result<String> start(@PathVariable Long id) {
        try {
            boolean success = reservationService.startUsing(id);
            return success ? Result.success("开始使用") : Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 结束使用
     */
    @PutMapping("/finish/{id}")
    public Result<String> finish(@PathVariable Long id) {
        try {
            boolean success = reservationService.finishUsing(id);
            return success ? Result.success("使用完成") : Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取用户预约列表
     */
    @GetMapping("/user/{userId}")
    public Result<List<Reservation>> getUserReservations(@PathVariable Long userId) {
        List<Reservation> list = reservationService.getUserReservations(userId);
        return Result.success(list);
    }
    
    /**
     * 获取设备预约列表
     */
    @GetMapping("/equipment/{equipmentId}")
    public Result<List<Reservation>> getEquipmentReservations(@PathVariable Long equipmentId) {
        List<Reservation> list = reservationService.getEquipmentReservations(equipmentId);
        return Result.success(list);
    }
    
    /**
     * 检查时间冲突
     */
    @GetMapping("/checkConflict")
    public Result<Boolean> checkConflict(@RequestParam Long equipmentId,
                                         @RequestParam String startTime,
                                         @RequestParam String endTime,
                                         @RequestParam(required = false) Long excludeId) {
        boolean conflict = reservationService.checkTimeConflict(equipmentId, startTime, endTime, excludeId);
        return Result.success(conflict);
    }
    
    /**
     * 获取某天某设备的已预约时间段（只返回审核通过的）
     */
    @GetMapping("/occupiedTimes")
    public Result<List<java.util.Map<String, String>>> getOccupiedTimes(
            @RequestParam Long equipmentId,
            @RequestParam(required = false) String date) {
        if (date != null && !date.isEmpty()) {
            List<java.util.Map<String, String>> occupiedTimes = reservationService.getOccupiedTimesByDate(equipmentId, date);
            return Result.success(occupiedTimes);
        }
        return Result.success(new java.util.ArrayList<>());
    }
    
    /**
     * 获取设备未来N天的所有预约时间段（只返回审核通过的）
     */
    @GetMapping("/occupiedTimesByRange")
    public Result<List<java.util.Map<String, Object>>> getOccupiedTimesByRange(
            @RequestParam Long equipmentId,
            @RequestParam(defaultValue = "30") Integer days) {
        List<java.util.Map<String, Object>> occupiedTimes = reservationService.getOccupiedTimesByRange(equipmentId, days);
        return Result.success(occupiedTimes);
    }
}




