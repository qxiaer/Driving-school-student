package com.example.service;

import com.example.entity.Notification;
import com.example.mapper.NotificationMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 消息通知业务处理
 */
@Service
public class NotificationService {

    @Resource
    private NotificationMapper notificationMapper;

    public void add(Notification notification) {
        notificationMapper.insert(notification);
    }

    public void deleteById(Integer id) {
        notificationMapper.deleteById(id);
    }

    public void updateById(Notification notification) {
        notificationMapper.updateById(notification);
    }

    public Notification selectById(Integer id) {
        return notificationMapper.selectById(id);
    }

    public List<Notification> selectAll(Notification notification) {
        return notificationMapper.selectAll(notification);
    }

    public PageInfo<Notification> selectPage(Notification notification, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notification> list = notificationMapper.selectAll(notification);
        return PageInfo.of(list);
    }

    public List<Notification> selectByUserId(Integer userId) {
        return notificationMapper.selectByUserId(userId);
    }

    public int countUnread(Integer userId) {
        return notificationMapper.countUnread(userId);
    }

    public void markAsRead(Integer id) {
        notificationMapper.markAsRead(id);
    }

    public void markAllAsRead(Integer userId) {
        notificationMapper.markAllAsRead(userId);
    }
}
