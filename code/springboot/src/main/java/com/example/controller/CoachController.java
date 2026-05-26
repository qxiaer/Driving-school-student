package com.example.controller;

import com.example.common.Result;
import com.example.entity.Coach;
import com.example.service.CoachService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教练前端操作接口
 */
@RestController
@RequestMapping("/coach")
public class CoachController {

    @Resource
    private CoachService coachService;

    @PostMapping("/add")
    public Result add(@RequestBody Coach coach) {
        coachService.add(coach);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        coachService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Coach coach) {
        coachService.updateById(coach);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Coach coach = coachService.selectById(id);
        return Result.success(coach);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Coach coach) {
        List<Coach> list = coachService.selectAll(coach);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Coach coach,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Coach> page = coachService.selectPage(coach, pageNum, pageSize);
        return Result.success(page);
    }
}
