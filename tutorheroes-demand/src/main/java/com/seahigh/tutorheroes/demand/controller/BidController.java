package com.seahigh.tutorheroes.demand.controller;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.demand.DTO.BidDTO;
import com.seahigh.tutorheroes.demand.VO.BidVO;
import com.seahigh.tutorheroes.demand.constant.DemandStatusEnum;
import com.seahigh.tutorheroes.demand.model.Bid;
import com.seahigh.tutorheroes.demand.model.Demand;
import com.seahigh.tutorheroes.demand.service.BidService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/bid")
@Slf4j
public class BidController {
    @Resource
    private BidService bidService;

    @GetMapping("ping")
    public ServerResponseEntity<String> ping() { return ServerResponseEntity.success("bid pong"); }

    @PostMapping("/save")
    public ServerResponseEntity<String> createNewBid(@Valid @RequestBody BidDTO bidDTO) {
        Long demandId = bidDTO.getDemandId();
        Bid bid = BeanUtil.copyProperties(bidDTO, Bid.class);
        // 判断当前demand是否已经与其他导师匹配或超时
        Demand demand = bidService.getDemandById(demandId);
        if (demand.getStatus().equals(DemandStatusEnum.BID_ACCEPTED.value)) {
            return ServerResponseEntity.showFailMsg("当前需求已经与导师匹配");
        } else if (demand.getStatus().equals(DemandStatusEnum.TIME_OUT.value)) {
            return ServerResponseEntity.showFailMsg("当前需求已过期");
        } else {
            bid.setDemandId(demandId);
            // TODO: 登陆拦截，届时可以取消注释，目前用199号tutor做测试接口
            // bid.setTutorId(AuthUserContext.get().getId());
            bid.setTutorId(199L);
            log.info("新建bid的note为： {}", bid.getBiddingNote());
            bidService.createBid(bid);
            return ServerResponseEntity.success("OK!");
        }
    }

    @PutMapping("/accept")
    public ServerResponseEntity<String> acceptBid(@RequestParam Long bidId) {
        Long demandId = bidService.getBidById(bidId).getDemandId();
        Demand demand = bidService.getDemandById(demandId);
        if (demand == null) return ServerResponseEntity.showFailMsg("当前需求不存在");
        // 仅当当前demand处于等待招标当状态时，才可以进行接受招标操作
        if (demand.getStatus().equals(DemandStatusEnum.WAIT_BIDDING.value)) {
            demand.setStatus(DemandStatusEnum.BID_ACCEPTED.value);
            bidService.updateDemandById(demand);
            return ServerResponseEntity.success("OK!");
        } else if (demand.getStatus().equals(DemandStatusEnum.BID_ACCEPTED.value)) {
            return ServerResponseEntity.showFailMsg("当前需求已经与导师匹配");
        } else {
            return ServerResponseEntity.showFailMsg("当前需求已过期");
        }
    }

    @GetMapping
    public ServerResponseEntity<BidVO> getBidById(@RequestParam Long bidId) {
        BidVO bid = bidService.getBid(bidId);
        if (bid == null) return ServerResponseEntity.showFailMsg("当前bid不存在");
        return ServerResponseEntity.success(bid);
    }
}
