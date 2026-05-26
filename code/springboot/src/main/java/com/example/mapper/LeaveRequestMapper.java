package com.example.mapper;

import com.example.entity.LeaveRequest;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface LeaveRequestMapper {

    void insert(LeaveRequest leaveRequest);

    void deleteById(Integer id);

    void updateById(LeaveRequest leaveRequest);

    LeaveRequest selectById(Integer id);

    List<LeaveRequest> selectAll(LeaveRequest leaveRequest);

    @Select("select * from leave_request where coach_id = #{coachId} order by create_time desc")
    List<LeaveRequest> selectByCoachId(Integer coachId);

    @Select("select count(*) from leave_request where status = '待审核'")
    int countPending();
}
