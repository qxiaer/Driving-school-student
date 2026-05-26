package com.example.entity;

/**
 * 更换教练反馈
 */
public class Feedback {
    private Integer id;
    /** 学员ID */
    private Integer studentId;
    /** 学员姓名 */
    private String studentName;
    /** 当前教练ID */
    private Integer currentCoachId;
    /** 当前教练姓名 */
    private String currentCoachName;
    /** 更换原因 */
    private String reason;
    /** 处理状态 */
    private String status;
    /** 管理员回复 */
    private String reply;
    /** 创建时间 */
    private String createTime;
    /** 更新时间 */
    private String updateTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public Integer getCurrentCoachId() {
        return currentCoachId;
    }

    public void setCurrentCoachId(Integer currentCoachId) {
        this.currentCoachId = currentCoachId;
    }

    public String getCurrentCoachName() {
        return currentCoachName;
    }

    public void setCurrentCoachName(String currentCoachName) {
        this.currentCoachName = currentCoachName;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }
}
