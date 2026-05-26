package com.example.controller;

import com.example.common.Result;
import com.example.entity.Appointment;
import com.example.service.AppointmentService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预约练车前端操作接口
 */
@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    @Resource
    private AppointmentService appointmentService;

    @PostMapping("/add")
    public Result add(@RequestBody Appointment appointment) {
        appointmentService.add(appointment);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        appointmentService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Appointment appointment) {
        appointmentService.updateById(appointment);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Appointment appointment = appointmentService.selectById(id);
        return Result.success(appointment);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Appointment appointment) {
        List<Appointment> list = appointmentService.selectAll(appointment);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Appointment appointment,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Appointment> page = appointmentService.selectPage(appointment, pageNum, pageSize);
        return Result.success(page);
    }
}
