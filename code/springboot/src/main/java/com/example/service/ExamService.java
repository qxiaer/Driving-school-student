package com.example.service;

import com.example.entity.Exam;
import com.example.entity.Student;
import com.example.mapper.ExamMapper;
import com.example.mapper.StudentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 考试情况业务处理
 */
@Service
public class ExamService {

    @Resource
    private ExamMapper examMapper;
    
    @Resource
    private StudentMapper studentMapper;

    public void add(Exam exam) {
        examMapper.insert(exam);
        // 如果考试通过，更新学员的学习进度
        if ("通过".equals(exam.getStatus())) {
            updateStudentProgress(exam);
        }
    }

    public void deleteById(Integer id) {
        examMapper.deleteById(id);
    }

    public void updateById(Exam exam) {
        Exam oldExam = examMapper.selectById(exam.getId());
        examMapper.updateById(exam);
        
        // 如果考试状态改为通过，更新学员的学习进度
        if ("通过".equals(exam.getStatus()) && !"通过".equals(oldExam.getStatus())) {
            updateStudentProgress(exam);
        }
        
        // 如果考试状态改为未通过，增加挂科次数
        if ("未通过".equals(exam.getStatus()) && !"未通过".equals(oldExam.getStatus())) {
            updateFailCount(exam);
        }
    }
    
    /**
     * 更新挂科次数，并检查是否需要作废成绩
     */
    private void updateFailCount(Exam exam) {
        Student student = studentMapper.selectById(exam.getStudentId());
        if (student == null) {
            return;
        }
        
        boolean needReset = false;
        
        if ("科目二".equals(exam.getExamSubject())) {
            int failCount = (student.getSubject2FailCount() == null ? 0 : student.getSubject2FailCount()) + 1;
            student.setSubject2FailCount(failCount);
            if (failCount >= 5) {
                needReset = true;
            }
        } else if ("科目三".equals(exam.getExamSubject())) {
            int failCount = (student.getSubject3FailCount() == null ? 0 : student.getSubject3FailCount()) + 1;
            student.setSubject3FailCount(failCount);
            if (failCount >= 5) {
                needReset = true;
            }
        }
        
        // 如果达到5次挂科，成绩作废，需重新从科目一开始
        if (needReset) {
            student.setProgress("科目一");
            student.setSubject2FailCount(0);
            student.setSubject3FailCount(0);
        }
        
        studentMapper.updateById(student);
    }
    
    /**
     * 根据考试通过情况更新学员学习进度
     */
    private void updateStudentProgress(Exam exam) {
        Student student = studentMapper.selectById(exam.getStudentId());
        if (student == null) {
            return;
        }
        
        String newProgress = null;
        switch (exam.getExamSubject()) {
            case "科目一":
                newProgress = "科目二";
                // 重置科目二挂科次数
                student.setSubject2FailCount(0);
                break;
            case "科目二":
                newProgress = "科目三";
                // 重置科目三挂科次数
                student.setSubject3FailCount(0);
                break;
            case "科目三":
                newProgress = "科目四";
                // 记录科目三通过日期
                student.setSubject3PassDate(exam.getExamDate());
                break;
            case "科目四":
                newProgress = "已毕业";
                break;
        }
        
        if (newProgress != null) {
            student.setProgress(newProgress);
            studentMapper.updateById(student);
        }
    }

    public Exam selectById(Integer id) {
        return examMapper.selectById(id);
    }

    public List<Exam> selectAll(Exam exam) {
        return examMapper.selectAll(exam);
    }

    public PageInfo<Exam> selectPage(Exam exam, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Exam> list = examMapper.selectAll(exam);
        return PageInfo.of(list);
    }
}
