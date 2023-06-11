package com.seahigh.tutorheroes.demand.controller;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.demand.DTO.DemandDTO;
import com.seahigh.tutorheroes.demand.DTO.DemandQueryDTO;
import com.seahigh.tutorheroes.demand.VO.*;
import com.seahigh.tutorheroes.demand.constant.DemandStatusEnum;
import com.seahigh.tutorheroes.demand.model.Demand;
import com.seahigh.tutorheroes.demand.service.BidService;
import com.seahigh.tutorheroes.demand.service.DemandService;
// import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/demand")
@Slf4j
public class DemandController {
    @Resource
    private DemandService demandService;

    @Resource
    private BidService bidService;


    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("demand pong");
    }

    @PostMapping("/save")
    public ServerResponseEntity<String> createNewDemand(@Valid @RequestBody DemandDTO demandDTO) {
        Demand demand = BeanUtil.copyProperties(demandDTO, Demand.class);
        // TODO: 登陆拦截，届时可以取消注释，目前用22号user做测试接口
//        demand.setUserId(AuthUserContext.get().getId());
        demand.setUserId(22L);
        demand.setStatus(DemandStatusEnum.WAIT_BIDDING.value);
        log.info("creating new demand {}", demand.getDescription());
        demandService.createDemand(demand);
        return ServerResponseEntity.success("OK");
    }

    @GetMapping
    public ServerResponseEntity<DemandVO> getDemand(@RequestParam Long demandId) {
        DemandVO demandVO = demandService.getDemand(demandId);
        // TODO 通过 AuthUserContext 获取登陆用户的信息，判断是tutor还是user
        Boolean isTutor = true;
        if (isTutor) {
            TutorDemandVO tutorDemandVO = BeanUtil.copyProperties(demandVO, TutorDemandVO.class);
            return ServerResponseEntity.success(tutorDemandVO);
        } else {
            if (Objects.equals(demandVO.getStatus(), DemandStatusEnum.WAIT_BIDDING.value)) {
                UserDemandVO userDemandVO = BeanUtil.copyProperties(demandVO, UserDemandVO.class);
                List<BidVO> bidVOS = bidService.getBidsByDemandId(demandId);
                List<BidBasicVO> bids = bidVOS.stream().map(bidVO -> {
                    return BeanUtil.copyProperties(bidVO, BidBasicVO.class);
                }).collect(Collectors.toList());
                userDemandVO.setBids(bids);
                return ServerResponseEntity.success(userDemandVO);
            }
        }
        // 如果当前的需求是后台查看，需求已经过期或者当前需求无人竞标，返回的是 DemandVO
        return ServerResponseEntity.success(demandVO);
    }

    /**
     * 公寓需求池 （分页展示）
     * // TODO 后续需要改为 DemandBasicInfoVO，并且通过feignClient来调用page接口（后台管理）
     * // 现在用于测试数据
     */
    @GetMapping("/page")
    public ServerResponseEntity<PageVO<DemandVO>> getDemandInPage(@Valid PageDTO pageDTO, DemandQueryDTO demandQueryDTO){
        log.info("page size: {}, page num: {}", pageDTO.getPageSize(), pageDTO.getPageNum());
        return demandService.getDemandsInPage(pageDTO, demandQueryDTO);
    }

//    @GetMapping("/public-demand")
//    public ServerResponseEntity<PageVO<DemandVO>> getPublicDemandInPage(@Valid PageDTO pageDTO, DemandQueryDTO demandQueryDTO){
//        log.info("page size: {}, page num: {}", pageDTO.getPageSize(), pageDTO.getPageNum());
//        return demandService.getPublicDemandsInPage(pageDTO, demandQueryDTO);
//    }
}
