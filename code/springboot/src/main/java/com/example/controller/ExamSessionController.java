package com.example.controller;

import com.example.common.Result;
import com.example.entity.ExamSession;
import com.example.service.ExamSessionService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 考试场次接口
 */
@RestController
@RequestMapping("/examSession")
public class ExamSessionController {

    @Resource
    private ExamSessionService examSessionService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody ExamSession examSession) {
        examSessionService.add(examSession);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        examSessionService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody ExamSession examSession) {
        examSessionService.updateById(examSession);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ExamSession examSession = examSessionService.selectById(id);
        return Result.success(examSession);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(ExamSession examSession) {
        List<ExamSession> list = examSessionService.selectAll(examSession);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(ExamSession examSession,
                              @RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ExamSession> page = examSessionService.selectPage(examSession, pageNum, pageSize);
        return Result.success(page);
    }
}
