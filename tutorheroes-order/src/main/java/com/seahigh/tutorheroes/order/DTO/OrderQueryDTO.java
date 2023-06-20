package com.seahigh.tutorheroes.order.DTO;

import lombok.Data;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/2
 * @description
 */
@Data
public class OrderQueryDTO {
    private List<Integer> status;

    private Long timeCreatedFrom;

    private Long timeCreatedTo;

    private Long timeToDeliverFrom;

    private Long timeToDeliverTo;

//    private List<Long> timeCreated;

//    private List<Long> timeToDeliver;

    private Long customerId;

    private Long tutorId;
}
