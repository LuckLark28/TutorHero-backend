package com.seahigh.tutorheroes.order.DTO.demand;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DemandQueryDTO {
    private String businessType;

    private List<Long> courseCategoryId;

    private Long universityId;

    private Long deadlineFrom;

    private Long deadlineTo;

    private BigDecimal budgetFrom;

    private BigDecimal budgetTo;

    private Integer status;

    private Long userId;
}
