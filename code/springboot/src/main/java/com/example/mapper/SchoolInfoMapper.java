package com.example.mapper;

import com.example.entity.SchoolInfo;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SchoolInfoMapper {

    void insert(SchoolInfo schoolInfo);

    void deleteById(Integer id);

    void updateById(SchoolInfo schoolInfo);

    SchoolInfo selectById(Integer id);

    List<SchoolInfo> selectAll(SchoolInfo schoolInfo);

    @Select("select * from school_info limit 1")
    SchoolInfo selectFirst();
}
