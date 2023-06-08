package com.seahigh.tutorheroes.remote.business.DTO;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@Data
public class EmailDTO {

    @NotNull(message = "emailTo不能为空")
    private String emailTo;

    @NotNull(message = "subject不能为空")
    private String subject;

    @NotNull(message = "content不能为空")
    private String content;

    private Boolean openTrace = false;

}
