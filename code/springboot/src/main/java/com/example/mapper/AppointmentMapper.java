package com.example.mapper;

import com.example.entity.Appointment;
import java.util.List;

/**
 * 操作appointment相关数据接口
 */
public interface AppointmentMapper {

    int insert(Appointment appointment);

    int deleteById(Integer id);

    int updateById(Appointment appointment);

    Appointment selectById(Integer id);

    List<Appointment> selectAll(Appointment appointment);
}
