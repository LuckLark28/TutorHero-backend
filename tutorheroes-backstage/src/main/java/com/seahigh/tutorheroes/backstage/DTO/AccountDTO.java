package com.seahigh.tutorheroes.backstage.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@Data
public class AccountDTO {
    /**
     * id
     */
    private Long id;

    /**
     * 姓名
     */
    @NotNull(message = "姓名不能为空")
    private String name;

    /**
     * 手机号
     */
    @NotNull(message = "手机号不能为空")
    private String phone;

    /**
     * Email
     */
    @NotNull(message = "Email不能为空")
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
