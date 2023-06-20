package com.seahigh.tutorheroes.backstage.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class Account extends BaseModel {
    /**
     * 姓名
     */
    private String name;

    /**
     * 手机号
     */
    private String phone;

    /**
     * Email
     */
    private String email;

    /**
     * 密码
     */
    private String password;

    /**
     * 账号状态，0 禁用，1 正常
     */
    private Integer status;
}
