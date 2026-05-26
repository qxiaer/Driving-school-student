package com.example.entity;

/**
 * 学员
 */
public class Student extends Account {
    private Integer id;
    private String username;
    private String password;
    private String name;
    private String avatar;
    private String role;
    private String phone;
    /** 身份证号 */
    private String idCard;
    /** 报名车型 */
    private String carType;
    /** 学习进度 */
    private String progress;
    /** 教练ID */
    private Integer coachId;
    /** 教练姓名（用于显示） */
    private String coachName;
    /** 科目二挂科次数 */
    private Integer subject2FailCount;
    /** 科目三挂科次数 */
    private Integer subject3FailCount;
    /** 科目三通过日期 */
    private String subject3PassDate;

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getAvatar() {
        return avatar;
    }

    @Override
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    @Override
    public String getRole() {
        return role;
    }

    @Override
    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String getPhone() {
        return phone;
    }

    @Override
    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public String getCarType() {
        return carType;
    }

    public void setCarType(String carType) {
        this.carType = carType;
    }

    public String getProgress() {
        return progress;
    }

    public void setProgress(String progress) {
        this.progress = progress;
    }

    public Integer getCoachId() {
        return coachId;
    }

    public void setCoachId(Integer coachId) {
        this.coachId = coachId;
    }

    public String getCoachName() {
        return coachName;
    }

    public void setCoachName(String coachName) {
        this.coachName = coachName;
    }

    public Integer getSubject2FailCount() {
        return subject2FailCount;
    }

    public void setSubject2FailCount(Integer subject2FailCount) {
        this.subject2FailCount = subject2FailCount;
    }

    public Integer getSubject3FailCount() {
        return subject3FailCount;
    }

    public void setSubject3FailCount(Integer subject3FailCount) {
        this.subject3FailCount = subject3FailCount;
    }

    public String getSubject3PassDate() {
        return subject3PassDate;
    }

    public void setSubject3PassDate(String subject3PassDate) {
        this.subject3PassDate = subject3PassDate;
    }
}
