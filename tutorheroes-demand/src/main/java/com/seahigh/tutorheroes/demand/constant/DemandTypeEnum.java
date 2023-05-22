package com.seahigh.tutorheroes.demand.constant;

public enum DemandTypeEnum {
    /**
     * 需求的类别, 0: 课程辅导, 1: 作业辅导，2: 文书代写，3: 考前复习，4: 修改简历
     */
    COURSE_TUTORING("课程辅导", 0),
    HOMEWORK_TUTORING("作业辅导", 1),
    DOCUMENT_GHOSTWRITING("文书代写", 2),
    EXAM_REVISION("考前复习", 3),
    REVISE_CV("修改简历", 4),
    ;

    public String name;
    public Integer value;

    DemandTypeEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }
}
