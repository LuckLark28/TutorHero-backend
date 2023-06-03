package com.seahigh.tutorheroes.demand.DTO;

import lombok.Data;

@Data
public class DemandQueryDTO {
    private String type;

    private String courseCategoryId;

    private Long universityId;

    private String courseCode;

    private Long deadline;

    private Integer budgetCurrency;

    private Float budgetMoney;
}
