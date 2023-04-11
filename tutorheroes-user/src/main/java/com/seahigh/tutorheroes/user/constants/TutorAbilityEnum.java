package com.seahigh.tutorheroes.user.constants;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
public enum TutorAbilityEnum {
    /**
     * 文书类
     */
    BUSINESS("商科", 1),

    SCIENCE("理科", 2),

    ENGINEERING("工科", 3),

    ART("艺术", 4),

    LAW("法律", 5),

    MEDICAL("医学", 6),

    HUMANITIES("人文", 7),

    OTHER("其他", 8),
    ;

    private String name;
    private Integer codeBit;
    TutorAbilityEnum(String name, Integer codeBit) {
        this.name = name;
        this.codeBit = codeBit;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCodeBit() {
        return codeBit;
    }

    public void setCodeBit(Integer codeBit) {
        this.codeBit = codeBit;
    }
}
