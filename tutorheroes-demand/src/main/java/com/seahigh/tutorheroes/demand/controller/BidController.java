package com.seahigh.tutorheroes.demand.controller;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.demand.DTO.BidDTO;
import com.seahigh.tutorheroes.demand.model.Bid;
import com.seahigh.tutorheroes.demand.service.BidService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/bid")
@Slf4j
public class BidController {
    @Resource
    private BidService bidService;

    @GetMapping("ping")
    public ServerResponseEntity<String> ping() { return ServerResponseEntity.success("bid pong"); }

    @PostMapping("/post_bid")
    public ServerResponseEntity<String> createNewBid(@RequestParam Long demandId, @RequestBody BidDTO bidDTO) {
        Bid bid = BeanUtil.copyProperties(bidDTO, Bid.class);
        bid.setDemandId(demandId);
        // TODO: 登陆拦截，届时可以取消注释，目前用199号tutor做测试接口
        // bid.setTutorId(AuthUserContext.get().getId());
        bid.setTutorId(199L);
        log.info("新建bid的note为： {}", bid.getBiddingNote());
        bidService.createBid(bid);
        return ServerResponseEntity.success("OK!");
    }
}
