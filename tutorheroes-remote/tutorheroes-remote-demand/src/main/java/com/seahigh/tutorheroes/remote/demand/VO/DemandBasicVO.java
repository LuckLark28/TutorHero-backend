package com.seahigh.tutorheroes.remote.demand.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DemandBasicVO extends BaseVO {
    private Long id;
    private String title;
    private String mainImage;
}
