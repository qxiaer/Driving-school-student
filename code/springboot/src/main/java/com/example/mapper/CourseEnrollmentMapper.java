package com.example.mapper;

import com.example.entity.CourseEnrollment;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CourseEnrollmentMapper {

    void insert(CourseEnrollment courseEnrollment);

    void deleteById(Integer id);

    void updateById(CourseEnrollment courseEnrollment);

    CourseEnrollment selectById(Integer id);

    List<CourseEnrollment> selectAll(CourseEnrollment courseEnrollment);

    @Select("select * from course_enrollment where student_id = #{studentId}")
    List<CourseEnrollment> selectByStudentId(Integer studentId);

    @Select("select * from course_enrollment where course_id = #{courseId}")
    List<CourseEnrollment> selectByCourseId(Integer courseId);

    @Select("select count(*) from course_enrollment where course_id = #{courseId} and student_id = #{studentId}")
    int checkEnrollment(Integer courseId, Integer studentId);
}
