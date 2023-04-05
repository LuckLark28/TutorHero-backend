package com.seahigh.tutorheroes.ability.model;

import com.seahigh.tutorheroes.common.database.model.BaseModel;

public class Ability extends BaseModel {
    /**
     * tutorUuid, 其实本质是一个 userUuid
     */
    private String tutorUuid;

    /**
     * 能力的标题
     */
    private String title;

    /**
     * 能力的描述
     */
    private String description;

    /**
     * 能力的类型，比如：语言，数学，科学，艺术，商科，社科，工科，计算机，其他
     */
    private String type;

    /**
     * 能力的价格
     */
    private Integer price;

    /**
     * 能力的介绍视频
     */
    private String video;

}
