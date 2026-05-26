package com.example.mapper;

import com.example.entity.CoachAttendance;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CoachAttendanceMapper {

    void insert(CoachAttendance coachAttendance);

    void deleteById(Integer id);

    void updateById(CoachAttendance coachAttendance);

    CoachAttendance selectById(Integer id);

    List<CoachAttendance> selectAll(CoachAttendance coachAttendance);
}
