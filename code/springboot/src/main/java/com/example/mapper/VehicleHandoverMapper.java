package com.example.mapper;

import com.example.entity.VehicleHandover;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface VehicleHandoverMapper {

    void insert(VehicleHandover vehicleHandover);

    void deleteById(Integer id);

    void updateById(VehicleHandover vehicleHandover);

    VehicleHandover selectById(Integer id);

    List<VehicleHandover> selectAll(VehicleHandover vehicleHandover);
}
