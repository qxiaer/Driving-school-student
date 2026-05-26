package com.example.service;

import com.example.entity.CourseSchedule;
import com.example.mapper.CourseScheduleMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 课程安排业务处理
 */
@Service
public class CourseScheduleService {

    @Resource
    private CourseScheduleMapper courseScheduleMapper;

    @Resource
    private LeaveRequestService leaveRequestService;

    public void add(CourseSchedule courseSchedule) {
        try {
            // 检查教练是否在该日期请假
            if (leaveRequestService.isCoachOnLeave(courseSchedule.getCoachId(), courseSchedule.getCourseDate())) {
                String leaveInfo = leaveRequestService.getCoachLeaveInfo(courseSchedule.getCoachId(), courseSchedule.getCourseDate());
                throw new RuntimeException("无法创建课程：" + leaveInfo);
            }
            
            // 设置默认值
            if (courseSchedule.getEnrolledStudents() == null) {
                courseSchedule.setEnrolledStudents(0);
            }
            if (courseSchedule.getStatus() == null || courseSchedule.getStatus().isEmpty()) {
                courseSchedule.setStatus("可报名");
            }
            System.out.println("准备插入课程: " + courseSchedule.getCourseName());
            courseScheduleMapper.insert(courseSchedule);
            System.out.println("课程插入成功");
        } catch (Exception e) {
            System.err.println("插入课程失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("添加课程失败: " + e.getMessage());
        }
    }

    public void deleteById(Integer id) {
        courseScheduleMapper.deleteById(id);
    }

    public void updateById(CourseSchedule courseSchedule) {
        // 检查是否已满员
        if (courseSchedule.getEnrolledStudents() != null && courseSchedule.getMaxStudents() != null) {
            if (courseSchedule.getEnrolledStudents() >= courseSchedule.getMaxStudents()) {
                courseSchedule.setStatus("已满员");
            } else if ("已满员".equals(courseSchedule.getStatus())) {
                courseSchedule.setStatus("可报名");
            }
        }
        courseScheduleMapper.updateById(courseSchedule);
    }

    public CourseSchedule selectById(Integer id) {
        return courseScheduleMapper.selectById(id);
    }

    public List<CourseSchedule> selectAll(CourseSchedule courseSchedule) {
        return courseScheduleMapper.selectAll(courseSchedule);
    }

    public PageInfo<CourseSchedule> selectPage(CourseSchedule courseSchedule, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<CourseSchedule> list = courseScheduleMapper.selectAll(courseSchedule);
        return PageInfo.of(list);
    }

    public List<CourseSchedule> selectByCoachId(Integer coachId) {
        return courseScheduleMapper.selectByCoachId(coachId);
    }

    /**
     * 查询可申请的课程（学员端）
     */
    public List<CourseSchedule> selectAvailableCourses(Integer studentId, String courseType) {
        CourseSchedule query = new CourseSchedule();
        query.setCourseType(courseType);
        query.setStatus("可报名");
        return courseScheduleMapper.selectAll(query);
    }
}
