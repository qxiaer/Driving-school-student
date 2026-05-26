package com.example.mapper;

import com.example.entity.ExamSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ExamSessionMapper {

    void insert(ExamSession examSession);

    void deleteById(Integer id);

    void updateById(ExamSession examSession);

    ExamSession selectById(Integer id);

    List<ExamSession> selectAll(ExamSession examSession);

    @Select("update exam_session set booked_quota = booked_quota + 1 where id = #{id}")
    void increaseBookedQuota(Integer id);

    @Select("update exam_session set booked_quota = booked_quota - 1 where id = #{id} and booked_quota > 0")
    void decreaseBookedQuota(Integer id);
}
