package com.example.controller;

import com.example.common.Result;
import com.example.entity.SchoolInfo;
import com.example.service.SchoolInfoService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 驾校信息接口
 */
@RestController
@RequestMapping("/schoolInfo")
public class SchoolInfoController {

    @Resource
    private SchoolInfoService schoolInfoService;

    @PostMapping("/add")
    public Result add(@RequestBody SchoolInfo schoolInfo) {
        schoolInfoService.add(schoolInfo);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        schoolInfoService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody SchoolInfo schoolInfo) {
        schoolInfoService.updateById(schoolInfo);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        SchoolInfo schoolInfo = schoolInfoService.selectById(id);
        return Result.success(schoolInfo);
    }

    @GetMapping("/selectAll")
    public Result selectAll(SchoolInfo schoolInfo) {
        List<SchoolInfo> list = schoolInfoService.selectAll(schoolInfo);
        return Result.success(list);
    }

    @GetMapping("/selectFirst")
    public Result selectFirst() {
        SchoolInfo schoolInfo = schoolInfoService.selectFirst();
        return Result.success(schoolInfo);
    }
}
