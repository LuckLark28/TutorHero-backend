package com.seahigh.tutorheroes.service.controller.web;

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

@RestController("webServiceController")
@RequestMapping("/service")
@Slf4j
public class ServiceController {

    @Resource
    private ServiceGoodsService serviceGoodsService;

    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("service pong");
    }

    @PostMapping("/save")
    public ServerResponseEntity<String> saveNewService(@Valid @RequestBody ServiceGoodsDTO serviceGoodsDTO) {
        serviceGoodsDTO.setTutorId(AuthUserContext.get().getId());
        if (serviceGoodsDTO.getId() == null) {
            log.info("save new service goods: {}", serviceGoodsDTO);
            return serviceGoodsService.saveNewServiceGoods(serviceGoodsDTO);
        } else {
            log.info("update service goods: {}", serviceGoodsDTO);
            return serviceGoodsService.updateServiceGoods(serviceGoodsDTO);
        }
    }

    @GetMapping
    public ServerResponseEntity<ServiceGoodsVO> getServiceGoodsById(@RequestParam Long id) {
        return serviceGoodsService.getServiceGoods(id);
    }

    @PutMapping("/publish")
    public ServerResponseEntity<String> publishService(@RequestParam Long id) {
        return serviceGoodsService.publishService(id);
    }

    @PutMapping("/pause")
    public ServerResponseEntity<String> pause(@RequestParam Long id) {
        return serviceGoodsService.pause(id);
    }

    @PutMapping("/on-sale")
    public ServerResponseEntity<String> onSale(@RequestParam Long id) {
        return serviceGoodsService.onSale(id);
    }

    @GetMapping("/basic-info")
    public ServerResponseEntity<ServiceGoodsBasicInfoVO> getServiceBasicInfo(@RequestParam Long id) {
        return serviceGoodsService.getServiceGoodsBasicInfo(id);
    }

    /**
     * tutor 获取自己的服务列表，不做分页
     */
    @GetMapping("/list-by-tutor")
    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceGoodsBasicInfoByTutorId(@RequestParam(required = false) Long tutorId, @RequestParam(required = false) Integer status) {
        if (tutorId == null) {
            tutorId = AuthUserContext.get().getId();
        }
        return serviceGoodsService.getServiceGoodsBasicInfoByTutorId(tutorId, status);
    }

    @GetMapping("/home-recommend")
    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getHomeRecommendServiceGoods() {
        return serviceGoodsService.getHomeRecommendServiceGoods();
    }

    @GetMapping("/list-by-course-category-and-business-type")
    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceGoodsByCourseCategoryAndBusinessType(@RequestParam Long courseCategoryId, @RequestParam String businessType) {
        return serviceGoodsService.getServiceGoodsByCourseCategoryAndBusinessType(courseCategoryId, businessType);
    }

    @GetMapping("/price-package")
    public ServerResponseEntity<Map<String, ServicePricePackageVO>> getServicePricePackage(@RequestParam Long serviceGoodsId) {
        return serviceGoodsService.getServicePricePackage(serviceGoodsId);
    }
}
