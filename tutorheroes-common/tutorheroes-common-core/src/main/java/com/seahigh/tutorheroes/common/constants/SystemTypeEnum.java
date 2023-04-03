package com.seahigh.tutorheroes.common.constants;

public enum SystemTypeEnum {

    /**
     * Web 端
     */
    WEB(0),

    /**
     * app 端
     */
    APP(1),

    /**
     * 小程序 端
     */
    MINI_PROGRAM(2),

    /**
     * 后台管理端
     */
    PLATFORM(3),

    ;

    private final Integer value;

    public Integer value() {
        return value;
    }

    SystemTypeEnum(Integer value) {
        this.value = value;
    }

}
