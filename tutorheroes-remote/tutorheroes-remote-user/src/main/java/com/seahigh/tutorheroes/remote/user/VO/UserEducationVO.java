package com.seahigh.tutorheroes.remote.user.VO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@Data
public class UserEducationVO {
    private Long userId;
    private Long universityId;
    private String universityName;

    private String degree;
    private String major;
    private String startTime;
    private String endTime;
    private String status;

    private Boolean verified;
}
