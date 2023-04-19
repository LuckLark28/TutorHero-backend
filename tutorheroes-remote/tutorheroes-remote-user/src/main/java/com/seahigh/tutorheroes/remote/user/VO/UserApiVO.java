package com.seahigh.tutorheroes.remote.user.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 用户表VO
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper =true)
public class UserApiVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    private Long userId;

    private String nickName;

    /**
     * 头像的链接地址
     */
    private String avatar;

    private Integer status;
}
