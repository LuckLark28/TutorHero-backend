package com.seahigh.tutorheroes.order.controller.web;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.CustomOfferDTO;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.service.CustomOfferService;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
@RestController
@RequestMapping("/custom-offer")
@Slf4j
public class CustomOfferController {
    @Resource
    private CustomOfferService customOfferService;

    @PostMapping
    public ServerResponseEntity<CustomOfferVO> createCustomOffer(@Valid @RequestBody CustomOfferDTO customOfferDTO) {
        return ServerResponseEntity.success(customOfferService.create(customOfferDTO));
    }

    @PutMapping
    public ServerResponseEntity<CustomOfferVO> updateCustomOffer(@Valid @RequestBody CustomOfferDTO customOfferDTO) {
        return ServerResponseEntity.success(customOfferService.update(customOfferDTO));
    }

    @GetMapping
    public ServerResponseEntity<CustomOfferVO> getCustomOffer(@RequestParam Long customOfferId) {
        return ServerResponseEntity.success(customOfferService.getCustomerOffer(customOfferId));
    }

    @GetMapping("/by-demand")
    public ServerResponseEntity<List<CustomOfferVO>> getCustomOffersByDemand(@RequestParam Long demandId) {
        return ServerResponseEntity.success(customOfferService.getCustomOfferByDemand(demandId));
    }

    @GetMapping("/accepted-by-demand")
    public ServerResponseEntity<CustomOfferVO> getAcceptedCustomOfferByDemand(@RequestParam Long demandId) {
        return ServerResponseEntity.success(customOfferService.getAcceptedCustomOfferByDemand(demandId));
    }

    @GetMapping("/self-by-demand")
    public ServerResponseEntity<CustomOfferVO> getSelfCustomOfferByDemand(@RequestParam Long demandId) {
        return ServerResponseEntity.success(customOfferService.getCustomOfferByDemandAndTutor(demandId, AuthUserContext.get().getId()));
    }

    @GetMapping("/self")
    public ServerResponseEntity<PageVO<CustomOfferVO>> getSelfCustomOffer(@Valid PageDTO pageDTO, @RequestParam Integer status) {
        return ServerResponseEntity.success(customOfferService.getCustomOfferByTutor(pageDTO, AuthUserContext.get().getId(), status));
    }
}
