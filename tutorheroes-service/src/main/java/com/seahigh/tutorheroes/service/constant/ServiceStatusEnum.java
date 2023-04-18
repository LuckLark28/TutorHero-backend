package com.seahigh.tutorheroes.service.constant;

/**
 * @author wangyonggang
 * @date 2023/4/18
 * @description
 */
public enum ServiceStatusEnum {
    NOT_ON_SALE("未上架", 0),
    AUDITING("等待审核", 1),
    ON_SALE("已上架", 2),
    AUDIT_REJECT("审核驳回", 3),
    ;
    public Integer value;

    public String name;

    ServiceStatusEnum(String name, Integer value) {
        this.value = value;
        this.name = name;
    }
}
