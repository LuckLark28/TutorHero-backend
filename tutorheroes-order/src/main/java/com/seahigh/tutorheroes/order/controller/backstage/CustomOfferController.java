package com.seahigh.tutorheroes.order.controller.backstage;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.service.CustomOfferService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/27
 * @description
 */
@RestController("BackstageCustomOfferController")
@RequestMapping("/backstage/custom-offer")
public class CustomOfferController {
    @Resource
    private CustomOfferService customOfferService;

    @GetMapping("/by-demand")
    public ServerResponseEntity<List<CustomOfferVO>> getCustomOffersByDemand(@RequestParam Long demandId) {
        return ServerResponseEntity.success(customOfferService.getCustomOfferByDemand(demandId));
    }
}
