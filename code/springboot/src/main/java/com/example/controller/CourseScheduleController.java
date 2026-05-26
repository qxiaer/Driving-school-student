package com.example.controller;

import com.example.common.Result;
import com.example.entity.CourseSchedule;
import com.example.service.CourseScheduleService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程安排接口
 */
@RestController
@RequestMapping("/courseSchedule")
public class CourseScheduleController {

    @Resource
    private CourseScheduleService courseScheduleService;

    @PostMapping("/add")
    public Result add(@RequestBody CourseSchedule courseSchedule) {
        try {
            System.out.println("接收到课程数据: " + courseSchedule);
            courseScheduleService.add(courseSchedule);
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("添加课程失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        courseScheduleService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody CourseSchedule courseSchedule) {
        courseScheduleService.updateById(courseSchedule);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        CourseSchedule courseSchedule = courseScheduleService.selectById(id);
        return Result.success(courseSchedule);
    }

    @GetMapping("/selectAll")
    public Result selectAll(CourseSchedule courseSchedule) {
        List<CourseSchedule> list = courseScheduleService.selectAll(courseSchedule);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(
            CourseSchedule courseSchedule,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<CourseSchedule> page = courseScheduleService.selectPage(courseSchedule, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/selectByCoachId/{coachId}")
    public Result selectByCoachId(@PathVariable Integer coachId) {
        List<CourseSchedule> list = courseScheduleService.selectByCoachId(coachId);
        return Result.success(list);
    }

    /**
     * 查询可申请的课程（学员端）
     */
    @GetMapping("/selectAvailable")
    public Result selectAvailable(
            @RequestParam Integer studentId,
            @RequestParam(required = false) String courseType) {
        List<CourseSchedule> list = courseScheduleService.selectAvailableCourses(studentId, courseType);
        return Result.success(list);
    }
}
