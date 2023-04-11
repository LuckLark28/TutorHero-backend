package com.seahigh.tutorheroes.user.constants;

/**
 * @author wangyonggang
 * @date 2023/4/11
 * @description
 */
public enum TutorEducationStatusEnum {
    WAIT_FOR_VERIFY(0, "待审核"),
    VERIFY_SUCCESS(1, "验证通过"),
    VERIFY_FAIL(2, "验证驳回");

    private Integer value;
    private String description;

    TutorEducationStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
