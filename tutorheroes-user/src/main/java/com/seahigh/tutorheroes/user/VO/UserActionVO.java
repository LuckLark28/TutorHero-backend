package com.seahigh.tutorheroes.user.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.user.model.user.User;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/8/1
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserActionVO extends BaseVO {

    private Long userId;

    private String path;

    private String ip;

    private String nickname;

    private String avatar;

}
