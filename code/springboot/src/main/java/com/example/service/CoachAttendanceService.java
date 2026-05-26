package com.example.service;

import com.example.entity.CoachAttendance;
import com.example.mapper.CoachAttendanceMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 教练考勤业务处理
 */
@Service
public class CoachAttendanceService {

    @Resource
    private CoachAttendanceMapper coachAttendanceMapper;

    public void add(CoachAttendance coachAttendance) {
        coachAttendanceMapper.insert(coachAttendance);
    }

    public void deleteById(Integer id) {
        coachAttendanceMapper.deleteById(id);
    }

    public void updateById(CoachAttendance coachAttendance) {
        coachAttendanceMapper.updateById(coachAttendance);
    }

    public CoachAttendance selectById(Integer id) {
        return coachAttendanceMapper.selectById(id);
    }

    public List<CoachAttendance> selectAll(CoachAttendance coachAttendance) {
        return coachAttendanceMapper.selectAll(coachAttendance);
    }

    public PageInfo<CoachAttendance> selectPage(CoachAttendance coachAttendance, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<CoachAttendance> list = coachAttendanceMapper.selectAll(coachAttendance);
        return PageInfo.of(list);
    }
}
