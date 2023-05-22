package com.seahigh.tutorheroes.order.controller.web;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.CustomOfferDTO;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.service.CustomOfferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
@RestController
@RequestMapping("/order/custom-offer")
@Slf4j
public class CustomOfferController {
    @Resource
    private CustomOfferService customOfferService;

    @PostMapping
    public ServerResponseEntity<CustomOfferVO> createCustomOffer(@RequestBody CustomOfferDTO customOfferDTO) {
        return customOfferService.create(customOfferDTO);
    }

    @GetMapping
    public ServerResponseEntity<CustomOfferVO> getCustomOffer(@RequestParam Long customOfferId) {
        return ServerResponseEntity.success(customOfferService.getCustomerOffer(customOfferId));
    }
}
