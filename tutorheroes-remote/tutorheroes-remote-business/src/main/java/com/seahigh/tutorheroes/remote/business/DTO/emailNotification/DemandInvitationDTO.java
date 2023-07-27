package com.seahigh.tutorheroes.remote.business.DTO.emailNotification;

import lombok.Data;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/27
 * @description
 */
@Data
public class DemandInvitationDTO {

    private List<Long> toList;

    private Long demandId;

    private String businessType;

    private String courseCategoryName;

    private Long deadline;

    private String demandDetail;

}
