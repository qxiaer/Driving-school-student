package com.example.dto;

import java.util.List;

/**
 * 通知学员DTO
 */
public class NotifyStudentsDTO {
    /** 课程ID */
    private Integer courseId;
    /** 学员ID列表 */
    private List<Integer> studentIds;

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public List<Integer> getStudentIds() {
        return studentIds;
    }

    public void setStudentIds(List<Integer> studentIds) {
        this.studentIds = studentIds;
    }
}
