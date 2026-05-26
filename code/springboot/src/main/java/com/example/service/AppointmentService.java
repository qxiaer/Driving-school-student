package com.example.service;

import com.example.entity.Appointment;
import com.example.mapper.AppointmentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 预约练车业务处理
 */
@Service
public class AppointmentService {

    @Resource
    private AppointmentMapper appointmentMapper;

    @Resource
    private LeaveRequestService leaveRequestService;

    public void add(Appointment appointment) {
        // 检查教练是否在该日期请假
        if (leaveRequestService.isCoachOnLeave(appointment.getCoachId(), appointment.getAppointmentDate())) {
            String leaveInfo = leaveRequestService.getCoachLeaveInfo(appointment.getCoachId(), appointment.getAppointmentDate());
            throw new RuntimeException("无法预约：" + leaveInfo);
        }
        
        appointmentMapper.insert(appointment);
    }

    public void deleteById(Integer id) {
        appointmentMapper.deleteById(id);
    }

    public void updateById(Appointment appointment) {
        appointmentMapper.updateById(appointment);
    }

    public Appointment selectById(Integer id) {
        return appointmentMapper.selectById(id);
    }

    public List<Appointment> selectAll(Appointment appointment) {
        return appointmentMapper.selectAll(appointment);
    }

    public PageInfo<Appointment> selectPage(Appointment appointment, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Appointment> list = appointmentMapper.selectAll(appointment);
        return PageInfo.of(list);
    }
}
