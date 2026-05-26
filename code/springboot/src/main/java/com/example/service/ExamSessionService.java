package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.entity.ExamSession;
import com.example.exception.CustomException;
import com.example.mapper.ExamSessionMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 考试场次业务处理
 */
@Service
public class ExamSessionService {

    @Resource
    private ExamSessionMapper examSessionMapper;

    public void add(ExamSession examSession) {
        if (ObjectUtil.isEmpty(examSession.getStatus())) {
            examSession.setStatus("可预约");
        }
        if (ObjectUtil.isEmpty(examSession.getBookedQuota())) {
            examSession.setBookedQuota(0);
        }
        examSessionMapper.insert(examSession);
    }

    public void deleteById(Integer id) {
        examSessionMapper.deleteById(id);
    }

    public void updateById(ExamSession examSession) {
        examSessionMapper.updateById(examSession);
    }

    public ExamSession selectById(Integer id) {
        return examSessionMapper.selectById(id);
    }

    public List<ExamSession> selectAll(ExamSession examSession) {
        return examSessionMapper.selectAll(examSession);
    }

    public PageInfo<ExamSession> selectPage(ExamSession examSession, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ExamSession> list = examSessionMapper.selectAll(examSession);
        return PageInfo.of(list);
    }

    public void increaseBookedQuota(Integer id) {
        ExamSession session = examSessionMapper.selectById(id);
        if (session.getBookedQuota() >= session.getTotalQuota()) {
            throw new CustomException("该考试场次已满员");
        }
        examSessionMapper.increaseBookedQuota(id);
        // 检查是否满员
        session = examSessionMapper.selectById(id);
        if (session.getBookedQuota() >= session.getTotalQuota()) {
            session.setStatus("已满员");
            examSessionMapper.updateById(session);
        }
    }

    public void decreaseBookedQuota(Integer id) {
        examSessionMapper.decreaseBookedQuota(id);
        // 如果之前是满员状态，改回可预约
        ExamSession session = examSessionMapper.selectById(id);
        if ("已满员".equals(session.getStatus()) && session.getBookedQuota() < session.getTotalQuota()) {
            session.setStatus("可预约");
            examSessionMapper.updateById(session);
        }
    }
}
