package com.seahigh.tutorheroes.order.controller.web;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.demand.BidDTO;
import com.seahigh.tutorheroes.order.VO.demand.BidVO;
import com.seahigh.tutorheroes.order.VO.demand.DemandVO;
import com.seahigh.tutorheroes.order.constant.demand.DemandStatusEnum;
import com.seahigh.tutorheroes.order.service.demand.BidService;
import com.seahigh.tutorheroes.order.service.demand.DemandService;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/bid")
@Slf4j
public class BidController {
    @Resource
    private BidService bidService;
    @Resource
    private DemandService demandService;

    @PostMapping
    public ServerResponseEntity<String> createNewBid(@Valid @RequestBody BidDTO bidDTO) {
        return bidService.createBid(bidDTO);
    }

    @GetMapping("/by-demand")
    public ServerResponseEntity<List<BidVO>> getBidsByDemandId(@RequestParam Long demandId) {
        return ServerResponseEntity.success(bidService.getBidsByDemandId(demandId));
    }

    @GetMapping("/self-bids")
    public ServerResponseEntity<PageVO<BidVO>> getBidsByTutorId(@Valid PageDTO pageDTO, @RequestParam Integer bidStatus) {
        return bidService.getBidsByTutorId(pageDTO, AuthUserContext.get().getId(), bidStatus);
    }

//    @PutMapping("/accept")
//    public ServerResponseEntity<String> acceptBid(@RequestParam Long bidId) {
//        return bidService.acceptBid(bidId);
//    }

//    @GetMapping
//    public ServerResponseEntity<BidVO> getBidById(@RequestParam Long bidId) {
//        BidVO bid = bidService.getBid(bidId);
//        if (bid == null) return ServerResponseEntity.showFailMsg("当前bid不存在");
//        return ServerResponseEntity.success(bid);
//    }
}
