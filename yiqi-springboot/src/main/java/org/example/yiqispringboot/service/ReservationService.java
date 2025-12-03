package org.example.yiqispringboot.service;

import java.util.List;

import org.example.yiqispringboot.entity.Reservation;
import org.example.yiqispringboot.vo.ReservationVO;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 预约Service
 */
public interface ReservationService extends IService<Reservation> {
    
    /**
     * 分页查询预约（返回包含关联信息的VO）
     */
    IPage<ReservationVO> pageQuery(Integer current, Integer size, Long userId, Long equipmentId, String status);
    
    /**
     * 创建预约
     */
    Reservation createReservation(Reservation reservation);
    
    /**
     * 审核预约
     */
    boolean approveReservation(Long id, Long approverId, String opinion, boolean approved);
    
    /**
     * 取消预约
     */
    boolean cancelReservation(Long id, Long userId);
    
    /**
     * 开始使用
     */
    boolean startUsing(Long id);
    
    /**
     * 结束使用
     */
    boolean finishUsing(Long id);
    
    /**
     * 获取用户预约列表
     */
    List<Reservation> getUserReservations(Long userId);
    
    /**
     * 获取设备预约列表
     */
    List<Reservation> getEquipmentReservations(Long equipmentId);
    
    /**
     * 检查时间冲突
     */
    boolean checkTimeConflict(Long equipmentId, String startTime, String endTime, Long excludeId);
    
    /**
     * 获取某天某设备的已预约时间段（只返回审核通过的）
     */
    List<java.util.Map<String, String>> getOccupiedTimesByDate(Long equipmentId, String date);
    
    /**
     * 获取设备未来N天的所有预约时间段（只返回审核通过的）
     */
    List<java.util.Map<String, Object>> getOccupiedTimesByRange(Long equipmentId, Integer days);
}




