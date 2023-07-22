package com.seahigh.tutorheroes.university.DTO;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/21
 * @description
 */
@Data
public class OrderCaseDTO {

    private Long id;

    @NotNull(message = "案例描述不能为空")
    private String description;

    private Long tutorId;

    @NotNull(message = "业务类型不能为空")
    private Integer businessType;

    private Long universityId;

    private Long courseCategoryId;

    private String lot;

    @NotEmpty(message = "案例文件不能为空")
    private List<String> files;

}
