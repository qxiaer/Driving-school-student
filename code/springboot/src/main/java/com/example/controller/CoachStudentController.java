package com.example.controller;

import com.example.common.Result;
import com.example.entity.Student;
import com.example.service.StudentService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教练学员关系接口
 */
@RestController
@RequestMapping("/coachStudent")
public class CoachStudentController {

    @Resource
    private StudentService studentService;

    /**
     * 根据教练ID获取学员列表
     */
    @GetMapping("/selectByCoachId/{coachId}")
    public Result selectByCoachId(@PathVariable Integer coachId) {
        Student query = new Student();
        query.setCoachId(coachId);
        List<Student> list = studentService.selectAll(query);
        return Result.success(list);
    }
}
