package com.example.controller;

import com.example.common.Result;
import com.example.entity.CoachAttendance;
import com.example.service.CoachAttendanceService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教练考勤接口
 */
@RestController
@RequestMapping("/coachAttendance")
public class CoachAttendanceController {

    @Resource
    private CoachAttendanceService coachAttendanceService;

    @PostMapping("/add")
    public Result add(@RequestBody CoachAttendance coachAttendance) {
        coachAttendanceService.add(coachAttendance);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        coachAttendanceService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody CoachAttendance coachAttendance) {
        coachAttendanceService.updateById(coachAttendance);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        CoachAttendance coachAttendance = coachAttendanceService.selectById(id);
        return Result.success(coachAttendance);
    }

    @GetMapping("/selectAll")
    public Result selectAll(CoachAttendance coachAttendance) {
        List<CoachAttendance> list = coachAttendanceService.selectAll(coachAttendance);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(CoachAttendance coachAttendance,
                              @RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<CoachAttendance> page = coachAttendanceService.selectPage(coachAttendance, pageNum, pageSize);
        return Result.success(page);
    }
}
