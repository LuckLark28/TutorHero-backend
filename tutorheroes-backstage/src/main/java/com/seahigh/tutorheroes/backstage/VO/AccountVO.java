package com.seahigh.tutorheroes.backstage.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/5/29
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AccountVO extends BaseVO {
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
     * status
     */
    private Integer status;
}
