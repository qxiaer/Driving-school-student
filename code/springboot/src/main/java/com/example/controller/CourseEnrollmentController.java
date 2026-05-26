package com.example.controller;

import com.example.common.Result;
import com.example.entity.CourseEnrollment;
import com.example.service.CourseEnrollmentService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程报名接口
 */
@RestController
@RequestMapping("/courseEnrollment")
public class CourseEnrollmentController {

    @Resource
    private CourseEnrollmentService courseEnrollmentService;

    @PostMapping("/add")
    public Result add(@RequestBody CourseEnrollment courseEnrollment) {
        try {
            courseEnrollmentService.add(courseEnrollment);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        courseEnrollmentService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody CourseEnrollment courseEnrollment) {
        courseEnrollmentService.updateById(courseEnrollment);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        CourseEnrollment courseEnrollment = courseEnrollmentService.selectById(id);
        return Result.success(courseEnrollment);
    }

    @GetMapping("/selectAll")
    public Result selectAll(CourseEnrollment courseEnrollment) {
        List<CourseEnrollment> list = courseEnrollmentService.selectAll(courseEnrollment);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(
            CourseEnrollment courseEnrollment,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<CourseEnrollment> page = courseEnrollmentService.selectPage(courseEnrollment, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/selectByStudentId/{studentId}")
    public Result selectByStudentId(@PathVariable Integer studentId) {
        List<CourseEnrollment> list = courseEnrollmentService.selectByStudentId(studentId);
        return Result.success(list);
    }

    @GetMapping("/selectByCourseId/{courseId}")
    public Result selectByCourseId(@PathVariable Integer courseId) {
        List<CourseEnrollment> list = courseEnrollmentService.selectByCourseId(courseId);
        return Result.success(list);
    }

    /**
     * 通知学员参加课程
     */
    @PostMapping("/notifyStudents")
    public Result notifyStudents(@RequestBody com.example.dto.NotifyStudentsDTO dto) {
        try {
            courseEnrollmentService.notifyStudents(dto.getCourseId(), dto.getStudentIds());
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 学员申请课程
     */
    @PostMapping("/applyForCourse")
    public Result applyForCourse(@RequestBody CourseEnrollment courseEnrollment) {
        try {
            courseEnrollmentService.applyForCourse(courseEnrollment);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询待审核的申请
     */
    @GetMapping("/selectPending/{courseId}")
    public Result selectPending(@PathVariable Integer courseId) {
        List<CourseEnrollment> list = courseEnrollmentService.selectPending(courseId);
        return Result.success(list);
    }

    /**
     * 统计待审核数量
     */
    @GetMapping("/countPending/{courseId}")
    public Result countPending(@PathVariable Integer courseId) {
        int count = courseEnrollmentService.countPending(courseId);
        return Result.success(count);
    }

    /**
     * 通过申请
     */
    @PutMapping("/approve/{id}")
    public Result approve(@PathVariable Integer id) {
        try {
            courseEnrollmentService.approveApplication(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 拒绝申请
     */
    @PutMapping("/reject/{id}")
    public Result reject(@PathVariable Integer id) {
        try {
            courseEnrollmentService.rejectApplication(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
