package com.example.entity;

/**
 * 考试场次
 */
public class ExamSession {
    private Integer id;
    /** 考试科目 */
    private String examSubject;
    /** 考试地点（固定考点） */
    private String examLocation;
    /** 考试日期 */
    private String examDate;
    /** 当天总名额 */
    private Integer totalQuota;
    /** 已预约人数 */
    private Integer bookedQuota;
    /** 状态 */
    private String status;
    /** 备注说明 */
    private String remark;
    /** 创建时间 */
    private String createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getExamSubject() {
        return examSubject;
    }

    public void setExamSubject(String examSubject) {
        this.examSubject = examSubject;
    }

    public String getExamLocation() {
        return examLocation;
    }

    public void setExamLocation(String examLocation) {
        this.examLocation = examLocation;
    }

    public String getExamDate() {
        return examDate;
    }

    public void setExamDate(String examDate) {
        this.examDate = examDate;
    }

    public Integer getTotalQuota() {
        return totalQuota;
    }

    public void setTotalQuota(Integer totalQuota) {
        this.totalQuota = totalQuota;
    }

    public Integer getBookedQuota() {
        return bookedQuota;
    }

    public void setBookedQuota(Integer bookedQuota) {
        this.bookedQuota = bookedQuota;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}
