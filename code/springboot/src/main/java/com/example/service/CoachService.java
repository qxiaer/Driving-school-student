package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Coach;
import com.example.exception.CustomException;
import com.example.mapper.CoachMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 教练业务处理
 */
@Service
public class CoachService {

    @Resource
    private CoachMapper coachMapper;

    public void add(Coach coach) {
        Coach dbCoach = coachMapper.selectByUsername(coach.getUsername());
        if (ObjectUtil.isNotNull(dbCoach)) {
            throw new CustomException("用户名已存在");
        }
        if (ObjectUtil.isEmpty(coach.getPassword())) {
            coach.setPassword("123456");
        }
        if (ObjectUtil.isEmpty(coach.getName())) {
            coach.setName(coach.getUsername());
        }
        coach.setRole("教练");
        coachMapper.insert(coach);
    }

    public void deleteById(Integer id) {
        coachMapper.deleteById(id);
    }

    public void updateById(Coach coach) {
        coachMapper.updateById(coach);
    }

    public Coach selectById(Integer id) {
        return coachMapper.selectById(id);
    }

    public List<Coach> selectAll(Coach coach) {
        return coachMapper.selectAll(coach);
    }

    public PageInfo<Coach> selectPage(Coach coach, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Coach> list = coachMapper.selectAll(coach);
        return PageInfo.of(list);
    }

    public Account login(Account account) {
        Account dbCoach = coachMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbCoach)) {
            throw new CustomException("用户不存在");
        }
        if (!account.getPassword().equals(dbCoach.getPassword())) {
            throw new CustomException("账号或密码错误");
        }
        return dbCoach;
    }

    public void updatePassword(Account account) {
        Coach dbCoach = coachMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbCoach)) {
            throw new CustomException("用户不存在");
        }
        if (!account.getPassword().equals(dbCoach.getPassword())) {
            throw new CustomException("原密码错误");
        }
        dbCoach.setPassword(account.getNewPassword());
        coachMapper.updateById(dbCoach);
    }
}
