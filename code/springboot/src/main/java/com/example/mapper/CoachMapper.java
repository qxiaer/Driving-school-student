package com.example.mapper;

import com.example.entity.Coach;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作coach相关数据接口
 */
public interface CoachMapper {

    int insert(Coach coach);

    int deleteById(Integer id);

    int updateById(Coach coach);

    Coach selectById(Integer id);

    List<Coach> selectAll(Coach coach);

    @Select("select * from `coach` where username = #{username}")
    Coach selectByUsername(String username);
}
