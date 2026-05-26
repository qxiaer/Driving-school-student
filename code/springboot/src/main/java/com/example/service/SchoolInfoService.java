package com.example.service;

import com.example.entity.SchoolInfo;
import com.example.mapper.SchoolInfoMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 驾校信息业务处理
 */
@Service
public class SchoolInfoService {

    @Resource
    private SchoolInfoMapper schoolInfoMapper;

    public void add(SchoolInfo schoolInfo) {
        schoolInfoMapper.insert(schoolInfo);
    }

    public void deleteById(Integer id) {
        schoolInfoMapper.deleteById(id);
    }

    public void updateById(SchoolInfo schoolInfo) {
        schoolInfoMapper.updateById(schoolInfo);
    }

    public SchoolInfo selectById(Integer id) {
        return schoolInfoMapper.selectById(id);
    }

    public List<SchoolInfo> selectAll(SchoolInfo schoolInfo) {
        return schoolInfoMapper.selectAll(schoolInfo);
    }

    public SchoolInfo selectFirst() {
        return schoolInfoMapper.selectFirst();
    }
}
