package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Exam;
import com.example.entity.ExamBooking;
import com.example.entity.ExamSession;
import com.example.entity.Student;
import com.example.exception.CustomException;
import com.example.mapper.ExamBookingMapper;
import com.example.mapper.ExamMapper;
import com.example.mapper.StudentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 考试预约业务处理
 */
@Service
public class ExamBookingService {

    @Resource
    private ExamBookingMapper examBookingMapper;

    @Resource
    private ExamSessionService examSessionService;

    @Resource
    private StudentMapper studentMapper;

    @Resource
    private ExamMapper examMapper;

    @Transactional
    public void add(ExamBooking examBooking) {
        // 检查场次是否存在
        ExamSession session = examSessionService.selectById(examBooking.getSessionId());
        if (ObjectUtil.isNull(session)) {
            throw new CustomException("考试场次不存在");
        }
        
        // 检查是否已满员
        if (session.getBookedQuota() >= session.getTotalQuota()) {
            throw new CustomException("该考试场次已满员");
        }

        // 检查是否已经预约过该场次
        ExamBooking query = new ExamBooking();
        query.setStudentId(examBooking.getStudentId());
        query.setSessionId(examBooking.getSessionId());
        List<ExamBooking> existBookings = examBookingMapper.selectAll(query);
        for (ExamBooking booking : existBookings) {
            if (!"已取消".equals(booking.getStatus()) && !"已拒绝".equals(booking.getStatus())) {
                throw new CustomException("您已预约过该考试场次");
            }
        }

        // 获取学员信息
        Student student = studentMapper.selectById(examBooking.getStudentId());
        if (ObjectUtil.isNull(student)) {
            throw new CustomException("学员信息不存在");
        }

        // 验证驾考法规
        validateExamRules(student, session);

        if (ObjectUtil.isEmpty(examBooking.getStatus())) {
            examBooking.setStatus("待审核");
        }
        
        // 从场次中复制信息
        examBooking.setExamSubject(session.getExamSubject());
        examBooking.setExamDate(session.getExamDate());
        examBooking.setExamLocation(session.getExamLocation());
        
        examBookingMapper.insert(examBooking);
        
        // 增加已预约人数
        examSessionService.increaseBookedQuota(examBooking.getSessionId());
    }

    /**
     * 验证驾考法规
     */
    private void validateExamRules(Student student, ExamSession session) {
        String examSubject = session.getExamSubject();
        String progress = student.getProgress();

        // 1. 检查学习进度是否匹配
        if (!canBookExam(progress, examSubject)) {
            throw new CustomException("您当前的学习进度为：" + progress + "，不能预约" + examSubject);
        }

        // 2. 检查补考次数限制（科目二和科目三各5次机会）
        if ("科目二".equals(examSubject)) {
            if (student.getSubject2FailCount() != null && student.getSubject2FailCount() >= 5) {
                throw new CustomException("科目二已达到5次补考上限，需重新报名");
            }
        } else if ("科目三".equals(examSubject)) {
            if (student.getSubject3FailCount() != null && student.getSubject3FailCount() >= 5) {
                throw new CustomException("科目三已达到5次补考上限，需重新报名");
            }
        }

        // 3. 检查时间间隔要求
        if ("科目四".equals(examSubject)) {
            // 科目四特殊规则：科目三通过后当天即可考，但需在3年内完成
            if (student.getSubject3PassDate() == null) {
                throw new CustomException("需要先通过科目三才能预约科目四");
            }
            
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate subject3PassDate = LocalDate.parse(student.getSubject3PassDate(), formatter);
                LocalDate bookingDate = LocalDate.parse(session.getExamDate(), formatter);
                long yearsBetween = ChronoUnit.YEARS.between(subject3PassDate, bookingDate);
                
                if (yearsBetween >= 3) {
                    throw new CustomException("科目三通过已超过3年，成绩已作废，需重新报名");
                }
            } catch (CustomException e) {
                throw e;
            } catch (Exception e) {
                // 日期解析失败，忽略时间检查
            }
        } else {
            // 其他科目的时间间隔检查
            Exam queryExam = new Exam();
            queryExam.setStudentId(student.getId());
            queryExam.setExamSubject(getPreviousSubject(examSubject));
            List<Exam> previousExams = examMapper.selectAll(queryExam);

            // 找到最近一次通过的考试
            Exam latestPassedExam = null;
            for (Exam exam : previousExams) {
                if ("通过".equals(exam.getStatus())) {
                    if (latestPassedExam == null || 
                        (exam.getExamDate() != null && exam.getExamDate().compareTo(latestPassedExam.getExamDate()) > 0)) {
                        latestPassedExam = exam;
                    }
                }
            }

            if (latestPassedExam != null && latestPassedExam.getExamDate() != null) {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    LocalDate passedDate = LocalDate.parse(latestPassedExam.getExamDate(), formatter);
                    LocalDate bookingDate = LocalDate.parse(session.getExamDate(), formatter);
                    long daysBetween = ChronoUnit.DAYS.between(passedDate, bookingDate);

                    if ("科目二".equals(examSubject) && daysBetween < 10) {
                        throw new CustomException("科目一通过后需满10天才能预约科目二，您还需等待" + (10 - daysBetween) + "天");
                    } else if ("科目三".equals(examSubject) && daysBetween < 30) {
                        throw new CustomException("科目一通过后需满30天才能预约科目三，您还需等待" + (30 - daysBetween) + "天");
                    }
                } catch (CustomException e) {
                    throw e;
                } catch (Exception e) {
                    // 日期解析失败，忽略时间检查
                }
            }
        }

        // 4. 检查挂科后的10天冷却期
        Exam queryFailExam = new Exam();
        queryFailExam.setStudentId(student.getId());
        queryFailExam.setExamSubject(examSubject);
        List<Exam> sameSubjectExams = examMapper.selectAll(queryFailExam);

        Exam latestFailedExam = null;
        for (Exam exam : sameSubjectExams) {
            if ("未通过".equals(exam.getStatus())) {
                if (latestFailedExam == null || 
                    (exam.getExamDate() != null && exam.getExamDate().compareTo(latestFailedExam.getExamDate()) > 0)) {
                    latestFailedExam = exam;
                }
            }
        }

        if (latestFailedExam != null && latestFailedExam.getExamDate() != null) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate failedDate = LocalDate.parse(latestFailedExam.getExamDate(), formatter);
                LocalDate bookingDate = LocalDate.parse(session.getExamDate(), formatter);
                long daysBetween = ChronoUnit.DAYS.between(failedDate, bookingDate);

                if (daysBetween < 10) {
                    throw new CustomException("挂科后需满10天才能重新预约，您还需等待" + (10 - daysBetween) + "天");
                }
            } catch (CustomException e) {
                throw e;
            } catch (Exception e) {
                // 日期解析失败，忽略时间检查
            }
        }
    }

    /**
     * 判断当前进度是否可以预约指定科目
     */
    private boolean canBookExam(String progress, String examSubject) {
        if ("科目一".equals(examSubject)) {
            return "科目一".equals(progress);
        } else if ("科目二".equals(examSubject)) {
            return "科目二".equals(progress);
        } else if ("科目三".equals(examSubject)) {
            return "科目三".equals(progress);
        } else if ("科目四".equals(examSubject)) {
            return "科目四".equals(progress);
        }
        return false;
    }

    /**
     * 获取前一个科目
     */
    private String getPreviousSubject(String examSubject) {
        if ("科目二".equals(examSubject)) {
            return "科目一";
        } else if ("科目三".equals(examSubject)) {
            return "科目一";
        } else if ("科目四".equals(examSubject)) {
            return "科目三";
        }
        return null;
    }

    @Transactional
    public void deleteById(Integer id) {
        ExamBooking booking = examBookingMapper.selectById(id);
        if (ObjectUtil.isNotNull(booking) && "已通过".equals(booking.getStatus())) {
            // 减少已预约人数
            examSessionService.decreaseBookedQuota(booking.getSessionId());
        }
        examBookingMapper.deleteById(id);
    }

    @Transactional
    public void updateById(ExamBooking examBooking) {
        ExamBooking oldBooking = examBookingMapper.selectById(examBooking.getId());
        String oldStatus = oldBooking.getStatus();
        String newStatus = examBooking.getStatus();
        
        examBookingMapper.updateById(examBooking);
        
        // 如果状态从待审核变为已拒绝或已取消，需要减少人数
        if ("待审核".equals(oldStatus) && ("已拒绝".equals(newStatus) || "已取消".equals(newStatus))) {
            examSessionService.decreaseBookedQuota(oldBooking.getSessionId());
        }
    }

    public ExamBooking selectById(Integer id) {
        return examBookingMapper.selectById(id);
    }

    public List<ExamBooking> selectAll(ExamBooking examBooking) {
        return examBookingMapper.selectAll(examBooking);
    }

    public PageInfo<ExamBooking> selectPage(ExamBooking examBooking, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ExamBooking> list = examBookingMapper.selectAll(examBooking);
        return PageInfo.of(list);
    }
}
