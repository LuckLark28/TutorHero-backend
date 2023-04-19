package com.seahigh.tutorheroes.service.controller;

import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsDTO;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsQueryDTO;
import com.seahigh.tutorheroes.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.service.VO.ServiceGoodsVO;
import com.seahigh.tutorheroes.service.constant.ServiceStatusEnum;
import com.seahigh.tutorheroes.service.service.ServiceGoodsService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/service")
public class ServiceController {

    @Resource
    private ServiceGoodsService serviceGoodsService;

    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("service pong");
    }

    @PostMapping("/save")
    public ServerResponseEntity<String> saveNewService(@RequestBody ServiceGoodsDTO serviceGoodsDTO) {
        if (serviceGoodsDTO.getTutorId() != null) {
            if (!Objects.equals(AuthUserContext.get().getSysType(),SystemTypeEnum.PLATFORM.value())) {
                return ServerResponseEntity.showFailMsg("非法操作");
            }
        } else {
            serviceGoodsDTO.setTutorId(AuthUserContext.get().getId());
        }
        return serviceGoodsService.saveNewService(serviceGoodsDTO);
    }

    @GetMapping
    public ServerResponseEntity<ServiceGoodsVO> getServiceGoodsById(@RequestParam Long id) {
        return serviceGoodsService.getServiceGoods(id);
    }

    @PutMapping("/publish")
    public ServerResponseEntity<String> publishService(@RequestParam Long id) {
        return serviceGoodsService.publishService(id);
    }

    @PutMapping("/audit-pass")
    public ServerResponseEntity<String> auditPass(@RequestParam Long id) {
        return serviceGoodsService.auditPass(id);
    }

    @PutMapping("/audit-reject")
    public ServerResponseEntity<String> auditReject(@RequestParam Long id) {
        return serviceGoodsService.auditReject(id);
    }

    /**
     * tutor 获取自己的服务列表，不做分页
     * @param status
     * @return
     */
    @GetMapping("/list-by-tutor")
    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceGoodsBasicInfoByTutorId() {
        Long tutorId = AuthUserContext.get().getId();
        return serviceGoodsService.getServiceGoodsBasicInfoByTutorId(tutorId);
    }

    @GetMapping("/page-by-tutor")
    public ServerResponseEntity<PageVO<ServiceGoodsBasicInfoVO>> getServiceGoodsByTutorIdInPage(@Valid PageDTO pageDTO, ServiceGoodsQueryDTO queryDTO) {
        if (queryDTO.getTutorId() != null) {
            if (!Objects.equals(AuthUserContext.get().getSysType(), SystemTypeEnum.PLATFORM.value())) {
                return ServerResponseEntity.showFailMsg("非法操作");
            }
        } else {
            queryDTO.setTutorId(AuthUserContext.get().getId());
        }
        return serviceGoodsService.getServiceGoodsByTutorIdInPage(pageDTO, queryDTO);
    }

//    private void _checkTutorId(Long tutorId) {
//        if (tutorId != null) {
//            if (!Objects.equals(AuthUserContext.get().getSysType(), SystemTypeEnum.PLATFORM.value())) {
//                throw new TutorHeroesException("非法操作");
//            }
//        } else {
//            tutorId = AuthUserContext.get().getId();
//        }
//    }
}
