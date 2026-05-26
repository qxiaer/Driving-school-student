package com.example.mapper;

import com.example.entity.Exam;
import java.util.List;

/**
 * 操作exam相关数据接口
 */
public interface ExamMapper {

    int insert(Exam exam);

    int deleteById(Integer id);

    int updateById(Exam exam);

    Exam selectById(Integer id);

    List<Exam> selectAll(Exam exam);
}
