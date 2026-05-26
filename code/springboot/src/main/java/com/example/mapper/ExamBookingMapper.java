package com.example.mapper;

import com.example.entity.ExamBooking;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ExamBookingMapper {

    void insert(ExamBooking examBooking);

    void deleteById(Integer id);

    void updateById(ExamBooking examBooking);

    ExamBooking selectById(Integer id);

    List<ExamBooking> selectAll(ExamBooking examBooking);
}
