package com.seahigh.tutorheroes.order.controller.backstage;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.demand.DemandQueryDTO;
import com.seahigh.tutorheroes.order.VO.demand.DemandVO;
import com.seahigh.tutorheroes.order.constant.demand.DemandStatusEnum;
import com.seahigh.tutorheroes.order.service.demand.DemandService;
import com.seahigh.tutorheroes.remote.user.feign.TutorFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/27
 * @description
 */
@RestController("BackstageDemandController")
@Slf4j
@RequestMapping("/backstage/demand")
public class DemandController {
    @Resource
    private DemandService demandService;

    /**
     * 公寓需求池 （分页展示）
     */
    @GetMapping
    public ServerResponseEntity<PageVO<DemandVO>> getDemandInPage(@Valid PageDTO pageDTO, DemandQueryDTO demandQueryDTO){
        log.info("getDemandInPage");
        log.info("page size: {}, page num: {}", pageDTO.getPageSize(), pageDTO.getPageNum());
        log.info("demandQueryDTO: {}", demandQueryDTO);

        return demandService.getDemandsInPage(pageDTO, demandQueryDTO, demandQueryDTO.getStatus());
    }
}
