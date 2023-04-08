package com.seahigh.tutorheroes.remote.user.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.seahigh.tutorheroes.common.serializer.ImgJsonSerializer;
import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;

/**
 * 用户表VO
 */
@Data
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
