package com.seahigh.tutorheroes.service.controller.backstage;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.service.DTO.BackstageServiceQueryDTO;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsDTO;
import com.seahigh.tutorheroes.service.VO.ServiceGoodsVO;
import com.seahigh.tutorheroes.service.service.ServiceGoodsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@RestController("backstageServiceController")
@RequestMapping("/backstage")
@Slf4j
public class ServiceController {

    @Resource
    private ServiceGoodsService serviceGoodsService;

    @PutMapping("/audit-pass")
    public ServerResponseEntity<String> auditPass(@RequestParam Long id) {
        serviceGoodsService.auditPass(id);
        return ServerResponseEntity.success("OK");
    }

    @PutMapping("/audit-reject")
    public ServerResponseEntity<String> auditReject(@RequestParam Long id) {
        serviceGoodsService.auditReject(id);
        return ServerResponseEntity.success("OK");
    }

    @PutMapping("/off-sale")
    public ServerResponseEntity<String> offSale(@RequestParam Long id) {
        serviceGoodsService.offSale(id);
        return ServerResponseEntity.success("OK");
    }

    @PutMapping
    public ServerResponseEntity<String> updateService(@RequestBody ServiceGoodsDTO serviceGoodsDTO) {
        if (serviceGoodsDTO.getId() == null) {
            return ServerResponseEntity.showFailMsg("id不能为空");
        }
        serviceGoodsService.backstageUpdateServiceGoods(serviceGoodsDTO);
        return ServerResponseEntity.success("OK");
    }

    @GetMapping("/page")
    public ServerResponseEntity<PageVO<ServiceGoodsVO>> getServiceGoodsInPage(@Valid PageDTO pageDTO, BackstageServiceQueryDTO queryDTO) {
        log.info("get service goods in page: {}", queryDTO);
        log.info("page: {}", pageDTO);
        return ServerResponseEntity.success(serviceGoodsService.getServiceGoodsInPage(pageDTO, queryDTO));
    }
}
