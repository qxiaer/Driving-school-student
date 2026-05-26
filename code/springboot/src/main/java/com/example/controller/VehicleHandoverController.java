package com.example.controller;

import com.example.common.Result;
import com.example.entity.VehicleHandover;
import com.example.service.VehicleHandoverService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 车辆交接接口
 */
@RestController
@RequestMapping("/vehicleHandover")
public class VehicleHandoverController {

    @Resource
    private VehicleHandoverService vehicleHandoverService;

    @PostMapping("/add")
    public Result add(@RequestBody VehicleHandover vehicleHandover) {
        vehicleHandoverService.add(vehicleHandover);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        vehicleHandoverService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody VehicleHandover vehicleHandover) {
        vehicleHandoverService.updateById(vehicleHandover);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        VehicleHandover vehicleHandover = vehicleHandoverService.selectById(id);
        return Result.success(vehicleHandover);
    }

    @GetMapping("/selectAll")
    public Result selectAll(VehicleHandover vehicleHandover) {
        List<VehicleHandover> list = vehicleHandoverService.selectAll(vehicleHandover);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(VehicleHandover vehicleHandover,
                              @RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<VehicleHandover> page = vehicleHandoverService.selectPage(vehicleHandover, pageNum, pageSize);
        return Result.success(page);
    }
}
