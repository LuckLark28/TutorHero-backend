package com.seahigh.tutorheroes.order.DTO.demand;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DemandQueryDTO {
    private String businessType;

    private List<Long> courseCategoryIds;

    private Long universityId;

    private Long deadlineFrom;

    private Long deadlineTo;

    private BigDecimal budgetMoneyFrom;

    private BigDecimal budgetMoneyTo;
}
