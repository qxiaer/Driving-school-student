package com.example.controller;

import com.example.common.Result;
import com.example.entity.ExamBooking;
import com.example.service.ExamBookingService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 考试预约接口
 */
@RestController
@RequestMapping("/examBooking")
public class ExamBookingController {

    @Resource
    private ExamBookingService examBookingService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody ExamBooking examBooking) {
        examBookingService.add(examBooking);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        examBookingService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody ExamBooking examBooking) {
        examBookingService.updateById(examBooking);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ExamBooking examBooking = examBookingService.selectById(id);
        return Result.success(examBooking);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(ExamBooking examBooking) {
        List<ExamBooking> list = examBookingService.selectAll(examBooking);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(ExamBooking examBooking,
                              @RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ExamBooking> page = examBookingService.selectPage(examBooking, pageNum, pageSize);
        return Result.success(page);
    }
}
