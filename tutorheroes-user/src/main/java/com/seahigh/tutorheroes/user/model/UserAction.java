package com.seahigh.tutorheroes.user.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/8/1
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserAction extends BaseModel {

    private Long userId;

    private String path;

    private String ip;

}
