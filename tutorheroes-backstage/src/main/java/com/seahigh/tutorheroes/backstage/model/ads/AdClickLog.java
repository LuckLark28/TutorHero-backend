package com.seahigh.tutorheroes.backstage.model.ads;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/6/1
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AdClickLog extends BaseModel {
    private Long adId;

    /**
     * 0 banner 1 弹窗
     */
    private Integer type;

    private String ip;

    private Long userId;
}
