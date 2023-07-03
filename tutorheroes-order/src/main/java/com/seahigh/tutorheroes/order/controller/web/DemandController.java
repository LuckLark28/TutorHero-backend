package com.seahigh.tutorheroes.order.controller.web;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.demand.DemandDTO;
import com.seahigh.tutorheroes.order.DTO.demand.DemandQueryDTO;
import com.seahigh.tutorheroes.order.VO.demand.DemandVO;
import com.seahigh.tutorheroes.order.service.demand.DemandService;
import com.seahigh.tutorheroes.remote.order.constant.DemandStatusEnum;
import com.seahigh.tutorheroes.remote.user.feign.TutorFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/demand")
@Slf4j
public class DemandController {
    @Resource
    private DemandService demandService;
//    @Resource
//    private BidService bidService;
    @Resource
    private TutorFeignClient tutorFeignClient;

    @PostMapping
    public ServerResponseEntity<String> createNewDemand(@Valid @RequestBody DemandDTO demandDTO) {
        return demandService.createDemand(demandDTO);
    }

    @GetMapping
    public ServerResponseEntity<DemandVO> getDemand(@RequestParam Long demandId) {
        return ServerResponseEntity.success(demandService.getDemand(demandId));
    }

    /**
     * 公寓需求池 （分页展示）
     */
    @GetMapping("/tutor-page")
    public ServerResponseEntity<PageVO<DemandVO>> getDemandInPage(@Valid PageDTO pageDTO, DemandQueryDTO demandQueryDTO){
        log.info("getDemandInPage");
        log.info("page size: {}, page num: {}", pageDTO.getPageSize(), pageDTO.getPageNum());
        log.info("demandQueryDTO: {}", demandQueryDTO);

        List<Long> tutorAbilities = tutorFeignClient.getTutorAbilities(AuthUserContext.get().getId()).getData();
        if (demandQueryDTO.getCourseCategoryId() != null && demandQueryDTO.getCourseCategoryId().size() > 0) {
            for (Long courseCategoryId : demandQueryDTO.getCourseCategoryId()) {
                if (!tutorAbilities.contains(courseCategoryId)) {
                    return ServerResponseEntity.showFailMsg("您没有权限查看该课程类别的需求");
                }
            }
        } else {
            return ServerResponseEntity.showFailMsg("专业方向不能为空");
        }

        return demandService.getDemandsInPage(pageDTO, demandQueryDTO, DemandStatusEnum.WAIT_BIDDING.getValue());
    }

    /**
     * 个人发布的需求 （分页展示）
     * @param pageDTO 分页参数
     * @return 个人发布的需求
     */
    @GetMapping("/user-page")
    public ServerResponseEntity<PageVO<DemandVO>> getSelfPublishedDemand(@Valid PageDTO pageDTO, Integer status) {
        return demandService.getSelfPublishedDemandInPage(pageDTO, AuthUserContext.get().getId(), status);
    }

    @PutMapping("/publish")
    public ServerResponseEntity<Boolean> publishDemand(@RequestParam Long demandId) {
        return ServerResponseEntity.success(demandService.publishDemand(demandId));
    }

//    @GetMapping("/public-demand")
//    public ServerResponseEntity<PageVO<DemandVO>> getPublicDemandInPage(@Valid PageDTO pageDTO, DemandQueryDTO demandQueryDTO){
//        log.info("page size: {}, page num: {}", pageDTO.getPageSize(), pageDTO.getPageNum());
//        return demandService.getPublicDemandsInPage(pageDTO, demandQueryDTO);
//    }
}
