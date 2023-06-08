package com.seahigh.tutorheroes.demand.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class DemandQueryDTO {
    @NotNull(message = "type不能为空")
    private String type;

    @NotNull(message = "courseCategoryId不能为空")
    private Long courseCategoryId;

    @NotNull(message = "universityId不能为空")
    private Long universityId;

    @NotNull(message = "courseCode不能为空")
    private String courseCode;

    @NotNull(message = "deadlineStart不能为空")
    private Long deadlineStart;

    @NotNull(message = "deadlineEnd不能为空")
    private Long deadlineEnd;

    @NotNull(message = "budgetCurrency不能为空")
    private Integer budgetCurrency;

    @NotNull(message = "budgetMoneyMin不能为空")
    private BigDecimal budgetMoneyMin;

    @NotNull(message = "budgetMoneyMax不能为空")
    private BigDecimal budgetMoneyMax;
}
