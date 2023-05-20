package com.seahigh.tutorheroes.business.VO;


import lombok.Data;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/11
 * @description
 */
@Data
public class OssVO {
    private String accessid;

    private String policy;

    private String signature;

    private String dir;

    private String host;

    private Integer expire;

    private String fileName;

    private String actionUrl;

    /**
     * url列表--minio中一条链接对应一个上传的文件
     */
    private List<OssVO> ossList;
}
