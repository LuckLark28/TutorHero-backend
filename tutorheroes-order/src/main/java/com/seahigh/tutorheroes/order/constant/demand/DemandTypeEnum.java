package com.seahigh.tutorheroes.order.constant.demand;

public enum DemandTypeEnum {
    /**
     * 需求的类别, 0: 课程辅导, 1: 作业辅导，2: 文书代写，3: 考前复习，4: 修改简历
     */
    COURSE_TUTORING("课程辅导", 0),
    HOMEWORK_TUTORING("作业辅导", 1),
    DOCUMENT_GHOSTWRITING("文书代写", 2),
    EXAM_REVISION("考前复习", 3),
    REVISE_CV("修改简历", 4)
    ;

    public final String name;
    public final Integer value;

    public String getName() {
        return name;
    }

    public Integer getValue() {
        return value;
    }

    public static DemandTypeEnum getByValue(Integer value) {
        for (DemandTypeEnum e : DemandTypeEnum.values()) {
            if (e.getValue().equals(value)) {
                return e;
            }
        }
        return null;
    }

    DemandTypeEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }
}
