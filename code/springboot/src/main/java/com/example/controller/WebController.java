package com.example.controller;

import com.example.common.Result;
import com.example.entity.Account;
import com.example.entity.Student;
import com.example.service.AdminService;
import com.example.service.CoachService;
import com.example.service.StudentService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;


@RestController
public class WebController {

    @Resource
    private AdminService adminService;
    @Resource
    private CoachService coachService;
    @Resource
    private StudentService studentService;

    /**
     * 默认请求接口
     */
    @GetMapping("/")
    public Result hello() {
        return Result.success("驾校学员管理系统API");
    }

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody Account account) {
        Account ac = null;
        if ("ADMIN".equals(account.getRole())) {
            ac = adminService.login(account);
        } else if ("COACH".equals(account.getRole())) {
            ac = coachService.login(account);
        } else if ("STUDENT".equals(account.getRole())) {
            ac = studentService.login(account);
        }
        return Result.success(ac);
    }

    /**
     * 学员注册
     */
    @PostMapping("/register")
    public Result register(@RequestBody Student student) {
        studentService.add(student);
        return Result.success();
    }

    /**
     * 修改密码
     */
    @PutMapping("/updatePassword")
    public Result updatePassword(@RequestBody Account account) {
        if ("ADMIN".equals(account.getRole())) {
            adminService.updatePassword(account);
        } else if ("COACH".equals(account.getRole())) {
            coachService.updatePassword(account);
        } else if ("STUDENT".equals(account.getRole())) {
            studentService.updatePassword(account);
        }
        return Result.success();
    }
}
