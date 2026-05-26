package com.example.service;

import com.example.entity.Appointment;
import com.example.entity.CourseSchedule;
import com.example.entity.LeaveRequest;
import com.example.entity.Notification;
import com.example.mapper.AppointmentMapper;
import com.example.mapper.CourseScheduleMapper;
import com.example.mapper.LeaveRequestMapper;
import com.example.mapper.NotificationMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 请假申请业务处理
 */
@Service
public class LeaveRequestService {

    @Resource
    private LeaveRequestMapper leaveRequestMapper;

    @Resource
    private NotificationMapper notificationMapper;

    @Resource
    private AppointmentMapper appointmentMapper;

    @Resource
    private CourseScheduleMapper courseScheduleMapper;

    @Transactional
    public void add(LeaveRequest leaveRequest) {
        // 检查请假时间段内是否有预约或课程安排
        List<String> conflicts = checkConflicts(leaveRequest.getCoachId(), 
                leaveRequest.getStartDate(), 
                leaveRequest.getEndDate());
        
        if (!conflicts.isEmpty()) {
            throw new RuntimeException("请假时间段内存在冲突：\n" + String.join("\n", conflicts));
        }

        // 设置默认状态
        if (leaveRequest.getStatus() == null || leaveRequest.getStatus().isEmpty()) {
            leaveRequest.setStatus("待审核");
        }
        leaveRequestMapper.insert(leaveRequest);

        // 发送通知给管理员（这里简化处理，实际应该获取所有管理员）
        Notification notification = new Notification();
        notification.setUserId(1); // 假设管理员ID为1
        notification.setUserName("管理员");
        notification.setUserRole("管理员");
        notification.setTitle("请假申请通知");
        notification.setContent(String.format("教练 %s 申请%s，时间：%s 至 %s（共%d天），原因：%s，请及时审核。",
                leaveRequest.getCoachName(),
                leaveRequest.getLeaveType(),
                leaveRequest.getStartDate(),
                leaveRequest.getEndDate(),
                leaveRequest.getDays(),
                leaveRequest.getReason()));
        notification.setType("系统通知");
        notification.setRelatedId(leaveRequest.getId());
        notification.setIsRead(0);

        notificationMapper.insert(notification);
    }

    /**
     * 检查请假时间段内是否有冲突
     */
    private List<String> checkConflicts(Integer coachId, String startDateStr, String endDateStr) {
        List<String> conflicts = new ArrayList<>();
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate startDate = LocalDate.parse(startDateStr, formatter);
            LocalDate endDate = LocalDate.parse(endDateStr, formatter);
            
            // 检查预约冲突
            Appointment appointmentQuery = new Appointment();
            appointmentQuery.setCoachId(coachId);
            List<Appointment> appointments = appointmentMapper.selectAll(appointmentQuery);
            
            for (Appointment appointment : appointments) {
                if (appointment.getAppointmentDate() != null) {
                    LocalDate appointmentDate = LocalDate.parse(appointment.getAppointmentDate(), formatter);
                    if (!appointmentDate.isBefore(startDate) && !appointmentDate.isAfter(endDate)) {
                        // 只检查待审核和已通过的预约
                        if ("待审核".equals(appointment.getStatus()) || "已通过".equals(appointment.getStatus())) {
                            conflicts.add(String.format("- %s 有学员 %s 的预约（%s）", 
                                    appointment.getAppointmentDate(), 
                                    appointment.getStudentName(),
                                    appointment.getAppointmentTime()));
                        }
                    }
                }
            }
            
            // 检查课程安排冲突
            CourseSchedule courseQuery = new CourseSchedule();
            courseQuery.setCoachId(coachId);
            List<CourseSchedule> courses = courseScheduleMapper.selectAll(courseQuery);
            
            for (CourseSchedule course : courses) {
                if (course.getCourseDate() != null) {
                    LocalDate courseDate = LocalDate.parse(course.getCourseDate(), formatter);
                    if (!courseDate.isBefore(startDate) && !courseDate.isAfter(endDate)) {
                        // 只检查可报名和已满员的课程
                        if ("可报名".equals(course.getStatus()) || "已满员".equals(course.getStatus())) {
                            conflicts.add(String.format("- %s 有课程安排：%s（%s-%s）", 
                                    course.getCourseDate(), 
                                    course.getCourseName(),
                                    course.getStartTime(),
                                    course.getEndTime()));
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("日期格式错误：" + e.getMessage());
        }
        
        return conflicts;
    }

    public void deleteById(Integer id) {
        leaveRequestMapper.deleteById(id);
    }

    public void updateById(LeaveRequest leaveRequest) {
        leaveRequestMapper.updateById(leaveRequest);
    }

    public LeaveRequest selectById(Integer id) {
        return leaveRequestMapper.selectById(id);
    }

    public List<LeaveRequest> selectAll(LeaveRequest leaveRequest) {
        return leaveRequestMapper.selectAll(leaveRequest);
    }

    public PageInfo<LeaveRequest> selectPage(LeaveRequest leaveRequest, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<LeaveRequest> list = leaveRequestMapper.selectAll(leaveRequest);
        return PageInfo.of(list);
    }

    public List<LeaveRequest> selectByCoachId(Integer coachId) {
        return leaveRequestMapper.selectByCoachId(coachId);
    }

    public int countPending() {
        return leaveRequestMapper.countPending();
    }

    /**
     * 审批请假申请
     */
    @Transactional
    public void approve(Integer id, Integer approverId, String approverName, String status, String remark) {
        LeaveRequest leaveRequest = leaveRequestMapper.selectById(id);
        if (leaveRequest == null) {
            throw new RuntimeException("请假申请不存在");
        }
        if (!"待审核".equals(leaveRequest.getStatus())) {
            throw new RuntimeException("该申请已处理");
        }

        // 更新审批信息
        leaveRequest.setStatus(status);
        leaveRequest.setApproverId(approverId);
        leaveRequest.setApproverName(approverName);
        leaveRequest.setApproveRemark(remark);
        leaveRequestMapper.updateById(leaveRequest);

        // 发送通知给教练
        Notification notification = new Notification();
        notification.setUserId(leaveRequest.getCoachId());
        notification.setUserName(leaveRequest.getCoachName());
        notification.setUserRole("教练");
        notification.setTitle("请假申请审批结果");
        
        if ("已通过".equals(status)) {
            notification.setContent(String.format("您的%s申请（%s 至 %s）已通过审核。%s",
                    leaveRequest.getLeaveType(),
                    leaveRequest.getStartDate(),
                    leaveRequest.getEndDate(),
                    remark != null && !remark.isEmpty() ? "备注：" + remark : ""));
        } else {
            notification.setContent(String.format("您的%s申请（%s 至 %s）未通过审核。%s",
                    leaveRequest.getLeaveType(),
                    leaveRequest.getStartDate(),
                    leaveRequest.getEndDate(),
                    remark != null && !remark.isEmpty() ? "原因：" + remark : ""));
        }
        
        notification.setType("系统通知");
        notification.setRelatedId(id);
        notification.setIsRead(0);

        notificationMapper.insert(notification);
    }

    /**
     * 检查教练在指定日期是否请假
     */
    public boolean isCoachOnLeave(Integer coachId, String dateStr) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate checkDate = LocalDate.parse(dateStr, formatter);
            
            LeaveRequest query = new LeaveRequest();
            query.setCoachId(coachId);
            query.setStatus("已通过");
            List<LeaveRequest> leaveRequests = leaveRequestMapper.selectAll(query);
            
            for (LeaveRequest leave : leaveRequests) {
                LocalDate startDate = LocalDate.parse(leave.getStartDate(), formatter);
                LocalDate endDate = LocalDate.parse(leave.getEndDate(), formatter);
                
                if (!checkDate.isBefore(startDate) && !checkDate.isAfter(endDate)) {
                    return true;
                }
            }
        } catch (Exception e) {
            return false;
        }
        
        return false;
    }

    /**
     * 获取教练的请假信息（用于提示）
     */
    public String getCoachLeaveInfo(Integer coachId, String dateStr) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate checkDate = LocalDate.parse(dateStr, formatter);
            
            LeaveRequest query = new LeaveRequest();
            query.setCoachId(coachId);
            query.setStatus("已通过");
            List<LeaveRequest> leaveRequests = leaveRequestMapper.selectAll(query);
            
            for (LeaveRequest leave : leaveRequests) {
                LocalDate startDate = LocalDate.parse(leave.getStartDate(), formatter);
                LocalDate endDate = LocalDate.parse(leave.getEndDate(), formatter);
                
                if (!checkDate.isBefore(startDate) && !checkDate.isAfter(endDate)) {
                    return String.format("教练在 %s 至 %s 期间请假（%s）", 
                            leave.getStartDate(), 
                            leave.getEndDate(), 
                            leave.getLeaveType());
                }
            }
        } catch (Exception e) {
            return null;
        }
        
        return null;
    }
}
