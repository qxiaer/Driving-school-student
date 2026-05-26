package com.example.mapper;

import com.example.entity.CourseSchedule;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CourseScheduleMapper {

    void insert(CourseSchedule courseSchedule);

    void deleteById(Integer id);

    void updateById(CourseSchedule courseSchedule);

    CourseSchedule selectById(Integer id);

    List<CourseSchedule> selectAll(CourseSchedule courseSchedule);

    @Select("select * from course_schedule where coach_id = #{coachId}")
    List<CourseSchedule> selectByCoachId(Integer coachId);
}
