package com.seahigh.tutorheroes.tutor.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;

public class TutorEducation extends BaseModel {

    /**
     * 教师 uuid
     */
    private String tutorUuid;

    /**
     * 学校名称
     */
    private String schoolName;

    /**
     * 学历
     */
    private String education;

    /**
     * 专业
     */
    private String major;

    /**
     * 入学时间
     */
    private String startTime;

    /**
     * 毕业时间
     */
    private String endTime;

    /**
     * 学位
     */
    private String degree;

    /**
     * 学历证书
     */
    private String certificate;

    public String getTutorUuid() {
        return tutorUuid;
    }

    public void setTutorUuid(String tutorUuid) {
        this.tutorUuid = tutorUuid;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public String getCertificate() {
        return certificate;
    }

    public void setCertificate(String certificate) {
        this.certificate = certificate;
    }

}
