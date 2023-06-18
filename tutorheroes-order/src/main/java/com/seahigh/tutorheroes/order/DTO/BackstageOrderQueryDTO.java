package com.seahigh.tutorheroes.order.DTO;

import lombok.Data;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/18
 * @description
 */
@Data
public class BackstageOrderQueryDTO {
    private Long timeCreatedFrom;

    private Long timeCreateTo;

    private Long id;

    private Long customerId;

    private Long tutorId;

    private List<Integer> status;
}
