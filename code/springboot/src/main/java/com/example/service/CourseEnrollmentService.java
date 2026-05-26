package com.example.service;

import com.example.entity.CourseEnrollment;
import com.example.entity.CourseSchedule;
import com.example.entity.Notification;
import com.example.entity.Student;
import com.example.mapper.CourseEnrollmentMapper;
import com.example.mapper.CourseScheduleMapper;
import com.example.mapper.NotificationMapper;
import com.example.mapper.StudentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 课程报名业务处理
 */
@Service
public class CourseEnrollmentService {

    @Resource
    private CourseEnrollmentMapper courseEnrollmentMapper;

    @Resource
    private CourseScheduleMapper courseScheduleMapper;

    @Resource
    private StudentMapper studentMapper;

    @Resource
    private NotificationMapper notificationMapper;

    @Transactional
    public void add(CourseEnrollment courseEnrollment) {
        // 检查是否已经报名
        int count = courseEnrollmentMapper.checkEnrollment(courseEnrollment.getCourseId(), courseEnrollment.getStudentId());
        if (count > 0) {
            throw new RuntimeException("该学员已经报名该课程，请勿重复报名");
        }

        // 检查课程是否已满员
        CourseSchedule course = courseScheduleMapper.selectById(courseEnrollment.getCourseId());
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        if ("已满员".equals(course.getStatus())) {
            throw new RuntimeException("课程已满员，无法安排");
        }
        if ("已结束".equals(course.getStatus()) || "已取消".equals(course.getStatus())) {
            throw new RuntimeException("课程已结束或已取消，无法安排");
        }
        if (course.getEnrolledStudents() >= course.getMaxStudents()) {
            throw new RuntimeException("课程已满员，无法安排");
        }

        // 设置默认值
        if (courseEnrollment.getStatus() == null || courseEnrollment.getStatus().isEmpty()) {
            courseEnrollment.setStatus("已安排");
        }
        if (courseEnrollment.getAttendance() == null || courseEnrollment.getAttendance().isEmpty()) {
            courseEnrollment.setAttendance("未签到");
        }

        // 插入报名记录
        courseEnrollmentMapper.insert(courseEnrollment);

        // 更新课程已报名人数
        course.setEnrolledStudents(course.getEnrolledStudents() + 1);
        if (course.getEnrolledStudents() >= course.getMaxStudents()) {
            course.setStatus("已满员");
        }
        courseScheduleMapper.updateById(course);
    }

    @Transactional
    public void deleteById(Integer id) {
        // 获取报名记录
        CourseEnrollment enrollment = courseEnrollmentMapper.selectById(id);
        if (enrollment != null) {
            // 删除报名记录
            courseEnrollmentMapper.deleteById(id);

            // 更新课程已报名人数
            CourseSchedule course = courseScheduleMapper.selectById(enrollment.getCourseId());
            if (course != null && course.getEnrolledStudents() > 0) {
                course.setEnrolledStudents(course.getEnrolledStudents() - 1);
                if ("已满员".equals(course.getStatus())) {
                    course.setStatus("可报名");
                }
                courseScheduleMapper.updateById(course);
            }
        }
    }

    public void updateById(CourseEnrollment courseEnrollment) {
        courseEnrollmentMapper.updateById(courseEnrollment);
    }

    public CourseEnrollment selectById(Integer id) {
        return courseEnrollmentMapper.selectById(id);
    }

    public List<CourseEnrollment> selectAll(CourseEnrollment courseEnrollment) {
        return courseEnrollmentMapper.selectAll(courseEnrollment);
    }

    public PageInfo<CourseEnrollment> selectPage(CourseEnrollment courseEnrollment, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<CourseEnrollment> list = courseEnrollmentMapper.selectAll(courseEnrollment);
        return PageInfo.of(list);
    }

    public List<CourseEnrollment> selectByStudentId(Integer studentId) {
        return courseEnrollmentMapper.selectByStudentId(studentId);
    }

    public List<CourseEnrollment> selectByCourseId(Integer courseId) {
        return courseEnrollmentMapper.selectByCourseId(courseId);
    }

    /**
     * 通知学员参加课程
     */
    @Transactional
    public void notifyStudents(Integer courseId, List<Integer> studentIds) {
        // 获取课程信息
        CourseSchedule course = courseScheduleMapper.selectById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        if ("已结束".equals(course.getStatus()) || "已取消".equals(course.getStatus())) {
            throw new RuntimeException("课程已结束或已取消，无法通知学员");
        }

        // 检查人数限制
        if (studentIds.size() > course.getMaxStudents()) {
            throw new RuntimeException("通知学员数量超过课程最大学员数");
        }

        // 获取当前已通知的学员
        List<CourseEnrollment> existingEnrollments = courseEnrollmentMapper.selectByCourseId(courseId);
        
        // 删除不在新列表中的学员
        for (CourseEnrollment enrollment : existingEnrollments) {
            if (!studentIds.contains(enrollment.getStudentId())) {
                courseEnrollmentMapper.deleteById(enrollment.getId());
            }
        }

        // 添加新学员
        for (Integer studentId : studentIds) {
            // 检查是否已经通知
            int count = courseEnrollmentMapper.checkEnrollment(courseId, studentId);
            if (count == 0) {
                // 获取学员信息
                Student student = studentMapper.selectById(studentId);
                if (student == null) {
                    throw new RuntimeException("学员ID " + studentId + " 不存在");
                }
                
                // 创建新的报名记录
                CourseEnrollment enrollment = new CourseEnrollment();
                enrollment.setCourseId(courseId);
                enrollment.setStudentId(studentId);
                enrollment.setStudentName(student.getName());
                enrollment.setCoachId(course.getCoachId());
                enrollment.setCoachName(course.getCoachName());
                enrollment.setCourseName(course.getCourseName());
                enrollment.setCourseDate(course.getCourseDate());
                enrollment.setStartTime(course.getStartTime());
                enrollment.setEndTime(course.getEndTime());
                enrollment.setStatus("已安排");
                enrollment.setAttendance("未签到");
                
                courseEnrollmentMapper.insert(enrollment);
                
                // 发送通知给学员
                Notification notification = new Notification();
                notification.setUserId(studentId);
                notification.setUserName(student.getName());
                notification.setUserRole("学员");
                notification.setTitle("课程通知");
                notification.setContent(String.format("您已被安排参加\"%s\"课程，时间：%s %s-%s，地点：%s，请准时参加。",
                        course.getCourseName(),
                        course.getCourseDate(),
                        course.getStartTime(),
                        course.getEndTime(),
                        course.getLocation()));
                notification.setType("课程通知");
                notification.setRelatedId(courseId);
                notification.setIsRead(0);
                
                notificationMapper.insert(notification);
            }
        }

        // 更新课程已报名人数和状态
        course.setEnrolledStudents(studentIds.size());
        if (studentIds.size() >= course.getMaxStudents()) {
            course.setStatus("已满员");
        } else {
            course.setStatus("可报名");
        }
        courseScheduleMapper.updateById(course);
    }

    /**
     * 学员申请课程
     */
    @Transactional
    public void applyForCourse(CourseEnrollment courseEnrollment) {
        // 检查是否已经申请
        int count = courseEnrollmentMapper.checkEnrollment(courseEnrollment.getCourseId(), courseEnrollment.getStudentId());
        if (count > 0) {
            throw new RuntimeException("您已经申请过该课程");
        }

        // 检查课程是否存在
        CourseSchedule course = courseScheduleMapper.selectById(courseEnrollment.getCourseId());
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        if ("已满员".equals(course.getStatus())) {
            throw new RuntimeException("课程已满员");
        }
        if ("已结束".equals(course.getStatus()) || "已取消".equals(course.getStatus())) {
            throw new RuntimeException("课程已结束或已取消");
        }

        // 获取学员信息
        Student student = studentMapper.selectById(courseEnrollment.getStudentId());
        if (student == null) {
            throw new RuntimeException("学员不存在");
        }

        // 创建报名记录（待审核状态）
        courseEnrollment.setStudentName(student.getName());
        courseEnrollment.setCoachId(course.getCoachId());
        courseEnrollment.setCoachName(course.getCoachName());
        courseEnrollment.setCourseName(course.getCourseName());
        courseEnrollment.setCourseDate(course.getCourseDate());
        courseEnrollment.setStartTime(course.getStartTime());
        courseEnrollment.setEndTime(course.getEndTime());
        courseEnrollment.setStatus("待审核");
        courseEnrollment.setAttendance("未签到");

        courseEnrollmentMapper.insert(courseEnrollment);

        // 发送通知给教练
        Notification notification = new Notification();
        notification.setUserId(course.getCoachId());
        notification.setUserName(course.getCoachName());
        notification.setUserRole("教练");
        notification.setTitle("课程申请通知");
        notification.setContent(String.format("学员 %s 申请参加您的\"%s\"课程（%s %s-%s），请及时审核。",
                student.getName(),
                course.getCourseName(),
                course.getCourseDate(),
                course.getStartTime(),
                course.getEndTime()));
        notification.setType("课程通知");
        notification.setRelatedId(courseEnrollment.getCourseId());
        notification.setIsRead(0);

        notificationMapper.insert(notification);
    }

    /**
     * 查询待审核的申请
     */
    public List<CourseEnrollment> selectPending(Integer courseId) {
        CourseEnrollment query = new CourseEnrollment();
        query.setCourseId(courseId);
        query.setStatus("待审核");
        return courseEnrollmentMapper.selectAll(query);
    }

    /**
     * 统计待审核数量
     */
    public int countPending(Integer courseId) {
        List<CourseEnrollment> list = selectPending(courseId);
        return list.size();
    }

    /**
     * 通过申请
     */
    @Transactional
    public void approveApplication(Integer enrollmentId) {
        CourseEnrollment enrollment = courseEnrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("申请记录不存在");
        }
        if (!"待审核".equals(enrollment.getStatus())) {
            throw new RuntimeException("该申请已处理");
        }

        // 检查课程是否已满员
        CourseSchedule course = courseScheduleMapper.selectById(enrollment.getCourseId());
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        if (course.getEnrolledStudents() >= course.getMaxStudents()) {
            throw new RuntimeException("课程已满员，无法通过申请");
        }

        // 更新申请状态
        enrollment.setStatus("已安排");
        courseEnrollmentMapper.updateById(enrollment);

        // 更新课程已报名人数
        course.setEnrolledStudents(course.getEnrolledStudents() + 1);
        if (course.getEnrolledStudents() >= course.getMaxStudents()) {
            course.setStatus("已满员");
        }
        courseScheduleMapper.updateById(course);

        // 发送通知给学员
        Notification notification = new Notification();
        notification.setUserId(enrollment.getStudentId());
        notification.setUserName(enrollment.getStudentName());
        notification.setUserRole("学员");
        notification.setTitle("课程申请通过");
        notification.setContent(String.format("您申请的\"%s\"课程已通过审核，时间：%s %s-%s，请准时参加。",
                enrollment.getCourseName(),
                enrollment.getCourseDate(),
                enrollment.getStartTime(),
                enrollment.getEndTime()));
        notification.setType("课程通知");
        notification.setRelatedId(enrollment.getCourseId());
        notification.setIsRead(0);

        notificationMapper.insert(notification);
    }

    /**
     * 拒绝申请
     */
    @Transactional
    public void rejectApplication(Integer enrollmentId) {
        CourseEnrollment enrollment = courseEnrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("申请记录不存在");
        }
        if (!"待审核".equals(enrollment.getStatus())) {
            throw new RuntimeException("该申请已处理");
        }

        // 删除申请记录
        courseEnrollmentMapper.deleteById(enrollmentId);

        // 发送通知给学员
        Notification notification = new Notification();
        notification.setUserId(enrollment.getStudentId());
        notification.setUserName(enrollment.getStudentName());
        notification.setUserRole("学员");
        notification.setTitle("课程申请未通过");
        notification.setContent(String.format("抱歉，您申请的\"%s\"课程未通过审核。",
                enrollment.getCourseName()));
        notification.setType("课程通知");
        notification.setRelatedId(enrollment.getCourseId());
        notification.setIsRead(0);

        notificationMapper.insert(notification);
    }
}
