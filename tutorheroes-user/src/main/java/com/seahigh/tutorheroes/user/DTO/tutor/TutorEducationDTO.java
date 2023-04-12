package com.seahigh.tutorheroes.user.DTO.tutor;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
@Data
public class TutorEducationDTO {
    private Long id;

    private Long tutorId;

    @NotNull(message = "学校不能为空")
    private Long universityId;

    @NotNull(message = "学历不能为空")
    private Integer degree;

    @NotNull(message = "专业不能为空")
    private String major;

    @NotNull(message = "入学时间不能为空")
    private Long startTime;

    @NotNull(message = "毕业时间不能为空")
    private Long endTime;

    /**
     * 学历证书的图片地址
     */
    @NotNull(message = "学历证书不能为空")
    private String[] certificate;
}
