package com.seahigh.tutorheroes.service.controller.backstage;

import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsDTO;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsQueryDTO;
import com.seahigh.tutorheroes.service.VO.ServiceGoodsVO;
import com.seahigh.tutorheroes.service.VO.ServicePricePackageVO;
import com.seahigh.tutorheroes.service.service.ServiceGoodsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@RestController("backstageServiceController")
@Slf4j
public class ServiceController {

    @Resource
    private ServiceGoodsService serviceGoodsService;

    @PostMapping("/backstage-save")
    public ServerResponseEntity<String> saveNewService(@Valid @RequestBody ServiceGoodsDTO serviceGoodsDTO) {
        if (serviceGoodsDTO.getTutorId() == null) {
            return ServerResponseEntity.showFailMsg("tutor id 不可以为 null");
        }
        if (serviceGoodsDTO.getId() == null) {
            log.info("save new service goods: {}", serviceGoodsDTO);
            return serviceGoodsService.saveNewServiceGoods(serviceGoodsDTO);
        } else {
            log.info("update service goods: {}", serviceGoodsDTO);
            return serviceGoodsService.updateServiceGoods(serviceGoodsDTO);
        }
    }

    @PutMapping("/audit-pass")
    public ServerResponseEntity<String> auditPass(@RequestParam Long id) {
        return serviceGoodsService.auditPass(id);
    }

    @PutMapping("/audit-reject")
    public ServerResponseEntity<String> auditReject(@RequestParam Long id) {
        return serviceGoodsService.auditReject(id);
    }

    @PutMapping("/off-sale")
    public ServerResponseEntity<String> offSale(@RequestParam Long id) {
        return serviceGoodsService.offSale(id);
    }

    @GetMapping("/page")
    public ServerResponseEntity<PageVO<ServiceGoodsVO>> getServiceGoodsInPage(@Valid PageDTO pageDTO, ServiceGoodsQueryDTO queryDTO) {
        if (Objects.equals(queryDTO.getStatus(), -1)) {
            queryDTO.setStatus(null);
        }
        log.info("get service goods in page: {}", queryDTO);
        log.info("page: {}", pageDTO);
        return serviceGoodsService.getServiceGoodsInPage(pageDTO, queryDTO);
    }
}
