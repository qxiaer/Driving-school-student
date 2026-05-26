package com.example.controller;

import com.example.common.Result;
import com.example.entity.Notification;
import com.example.service.NotificationService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息通知接口
 */
@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Resource
    private NotificationService notificationService;

    @PostMapping("/add")
    public Result add(@RequestBody Notification notification) {
        notificationService.add(notification);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        notificationService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Notification notification) {
        notificationService.updateById(notification);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Notification notification = notificationService.selectById(id);
        return Result.success(notification);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Notification notification) {
        List<Notification> list = notificationService.selectAll(notification);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(
            Notification notification,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Notification> page = notificationService.selectPage(notification, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/selectByUserId/{userId}")
    public Result selectByUserId(@PathVariable Integer userId) {
        List<Notification> list = notificationService.selectByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/countUnread/{userId}")
    public Result countUnread(@PathVariable Integer userId) {
        int count = notificationService.countUnread(userId);
        return Result.success(count);
    }

    @PutMapping("/markAsRead/{id}")
    public Result markAsRead(@PathVariable Integer id) {
        notificationService.markAsRead(id);
        return Result.success();
    }

    @PutMapping("/markAllAsRead/{userId}")
    public Result markAllAsRead(@PathVariable Integer userId) {
        notificationService.markAllAsRead(userId);
        return Result.success();
    }
}
