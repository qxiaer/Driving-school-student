package com.example.mapper;

import com.example.entity.Student;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作student相关数据接口
 */
public interface StudentMapper {

    int insert(Student student);

    int deleteById(Integer id);

    int updateById(Student student);

    Student selectById(Integer id);

    List<Student> selectAll(Student student);

    @Select("select * from `student` where username = #{username}")
    Student selectByUsername(String username);
}
