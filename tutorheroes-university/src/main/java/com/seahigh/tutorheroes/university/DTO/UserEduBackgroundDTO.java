package com.seahigh.tutorheroes.university.DTO;

import javax.validation.constraints.NotNull;

public class UserEduBackgroundDTO {

    @NotNull(message = "学校不能为空")
    private Long universityId;

    @NotNull(message = "专业不能为空")
    private String major;

    @NotNull(message = "学位不能为空")
    private String degree;

    private Long startTime;
    private Long endTime;
    private Integer status;

}
