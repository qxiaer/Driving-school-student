package com.example.service;

import com.example.entity.VehicleHandover;
import com.example.mapper.VehicleHandoverMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 车辆交接业务处理
 */
@Service
public class VehicleHandoverService {

    @Resource
    private VehicleHandoverMapper vehicleHandoverMapper;

    public void add(VehicleHandover vehicleHandover) {
        vehicleHandoverMapper.insert(vehicleHandover);
    }

    public void deleteById(Integer id) {
        vehicleHandoverMapper.deleteById(id);
    }

    public void updateById(VehicleHandover vehicleHandover) {
        vehicleHandoverMapper.updateById(vehicleHandover);
    }

    public VehicleHandover selectById(Integer id) {
        return vehicleHandoverMapper.selectById(id);
    }

    public List<VehicleHandover> selectAll(VehicleHandover vehicleHandover) {
        return vehicleHandoverMapper.selectAll(vehicleHandover);
    }

    public PageInfo<VehicleHandover> selectPage(VehicleHandover vehicleHandover, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<VehicleHandover> list = vehicleHandoverMapper.selectAll(vehicleHandover);
        return PageInfo.of(list);
    }
}
