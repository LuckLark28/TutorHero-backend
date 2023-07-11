package com.seahigh.tutorheroes.service.controller.web;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsAutoGenerationDTO;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsDTO;
import com.seahigh.tutorheroes.service.service.ServiceGoodsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/23
 * @description
 */
@RestController
@RequestMapping
@Slf4j
public class TutorServiceController {
    @Resource
    private ServiceGoodsService serviceGoodsService;

    @PostMapping("/save")
    public ServerResponseEntity<Long> saveNewService(@Valid @RequestBody ServiceGoodsDTO serviceGoodsDTO) {
        serviceGoodsDTO.setTutorId(AuthUserContext.get().getId());
        Long serviceGoodsId = serviceGoodsDTO.getId();
        if (serviceGoodsDTO.getId() == null) {
            log.info("save new service goods: {}", serviceGoodsDTO);
            serviceGoodsId = serviceGoodsService.saveNewServiceGoods(serviceGoodsDTO);
        } else {
            log.info("update service goods: {}", serviceGoodsDTO);
            serviceGoodsService.updateServiceGoods(serviceGoodsDTO);
        }
        return ServerResponseEntity.success(serviceGoodsId);
    }

    @PostMapping("/auto-generate")
    public ServerResponseEntity<String> autoGenerateService(@Valid @RequestBody List<ServiceGoodsAutoGenerationDTO> serviceGoodsAutoGenerationDTO) {
        serviceGoodsService.autoGenerateService(AuthUserContext.get().getId(), serviceGoodsAutoGenerationDTO);
        return ServerResponseEntity.success("OK");
    }

    /**
     * tutor 获取自己的服务列表，不做分页
     */
    @GetMapping("/list-by-tutor")
    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceGoodsBasicInfoByTutorId(@RequestParam(required = false) Integer status) {
        return ServerResponseEntity.success(serviceGoodsService.getServiceGoodsBasicInfoByTutorId(AuthUserContext.get().getId(), status));
    }

    @PutMapping("/publish")
    public ServerResponseEntity<String> publishService(@RequestParam Long id) {
        serviceGoodsService.publishService(id);
        return ServerResponseEntity.success("OK");
    }

    @PutMapping("/pause")
    public ServerResponseEntity<String> pause(@RequestParam Long id) {
        serviceGoodsService.pause(id);
        return ServerResponseEntity.success("OK");
    }

    @PutMapping("/on-sale")
    public ServerResponseEntity<String> onSale(@RequestParam Long id) {
        serviceGoodsService.onSale(id);
        return ServerResponseEntity.success("OK");
    }
}
