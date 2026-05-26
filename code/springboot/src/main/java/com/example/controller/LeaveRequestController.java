package com.example.controller;

import com.example.common.Result;
import com.example.entity.LeaveRequest;
import com.example.service.LeaveRequestService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 请假申请接口
 */
@RestController
@RequestMapping("/leaveRequest")
public class LeaveRequestController {

    @Resource
    private LeaveRequestService leaveRequestService;

    @PostMapping("/add")
    public Result add(@RequestBody LeaveRequest leaveRequest) {
        try {
            leaveRequestService.add(leaveRequest);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        leaveRequestService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody LeaveRequest leaveRequest) {
        leaveRequestService.updateById(leaveRequest);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        LeaveRequest leaveRequest = leaveRequestService.selectById(id);
        return Result.success(leaveRequest);
    }

    @GetMapping("/selectAll")
    public Result selectAll(LeaveRequest leaveRequest) {
        List<LeaveRequest> list = leaveRequestService.selectAll(leaveRequest);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(
            LeaveRequest leaveRequest,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<LeaveRequest> page = leaveRequestService.selectPage(leaveRequest, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/selectByCoachId/{coachId}")
    public Result selectByCoachId(@PathVariable Integer coachId) {
        List<LeaveRequest> list = leaveRequestService.selectByCoachId(coachId);
        return Result.success(list);
    }

    @GetMapping("/countPending")
    public Result countPending() {
        int count = leaveRequestService.countPending();
        return Result.success(count);
    }

    /**
     * 审批请假申请
     */
    @PostMapping("/approve")
    public Result approve(@RequestBody Map<String, Object> params) {
        try {
            Integer id = (Integer) params.get("id");
            Integer approverId = (Integer) params.get("approverId");
            String approverName = (String) params.get("approverName");
            String status = (String) params.get("status");
            String remark = (String) params.get("remark");
            
            leaveRequestService.approve(id, approverId, approverName, status, remark);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 检查教练在指定日期是否请假
     */
    @GetMapping("/checkCoachLeave")
    public Result checkCoachLeave(@RequestParam Integer coachId, @RequestParam String date) {
        boolean isOnLeave = leaveRequestService.isCoachOnLeave(coachId, date);
        String leaveInfo = leaveRequestService.getCoachLeaveInfo(coachId, date);
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("isOnLeave", isOnLeave);
        result.put("leaveInfo", leaveInfo);
        
        return Result.success(result);
    }
}
