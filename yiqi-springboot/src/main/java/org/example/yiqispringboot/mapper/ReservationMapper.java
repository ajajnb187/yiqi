package org.example.yiqispringboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.yiqispringboot.entity.Reservation;

/**
 * 预约记录Mapper
 */
@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {
}