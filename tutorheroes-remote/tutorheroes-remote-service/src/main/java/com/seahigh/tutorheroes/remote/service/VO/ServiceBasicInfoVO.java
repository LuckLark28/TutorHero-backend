package com.seahigh.tutorheroes.remote.service.VO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@Data
public class ServiceBasicInfoVO {
    private Long id;

    private String tutorUuid;

    /**
     * 主图
     */
    private String mainImage;

    private String title;

}
