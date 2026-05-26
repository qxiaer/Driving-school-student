package com.example.controller;

import com.example.common.Result;
import com.example.entity.Exam;
import com.example.service.ExamService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 考试情况前端操作接口
 */
@RestController
@RequestMapping("/exam")
public class ExamController {

    @Resource
    private ExamService examService;

    @PostMapping("/add")
    public Result add(@RequestBody Exam exam) {
        examService.add(exam);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        examService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Exam exam) {
        examService.updateById(exam);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Exam exam = examService.selectById(id);
        return Result.success(exam);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Exam exam) {
        List<Exam> list = examService.selectAll(exam);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Exam exam,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Exam> page = examService.selectPage(exam, pageNum, pageSize);
        return Result.success(page);
    }
}
