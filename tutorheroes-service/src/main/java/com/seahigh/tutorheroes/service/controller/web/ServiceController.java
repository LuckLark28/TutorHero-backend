package com.seahigh.tutorheroes.service.controller.web;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceRateVO;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsQueryDTO;
import com.seahigh.tutorheroes.service.VO.ServiceGoodsVO;
import com.seahigh.tutorheroes.service.VO.ServicePricePackageVO;
import com.seahigh.tutorheroes.service.constant.ServiceGoodsStatusConstant;
import com.seahigh.tutorheroes.service.service.ServiceGoodsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController("webServiceController")
@RequestMapping("/ua")
@Slf4j
public class ServiceController {
    @Resource
    private ServiceGoodsService serviceGoodsService;

    @GetMapping("/ping")
    public ServerResponseEntity<String> ping() {
        return ServerResponseEntity.success("service pong");
    }

    @GetMapping
    public ServerResponseEntity<ServiceGoodsVO> getServiceGoodsById(@RequestParam Long id) {
        return serviceGoodsService.getServiceGoods(id);
    }

//    @GetMapping("/basic-info")
//    public ServerResponseEntity<ServiceGoodsBasicInfoVO> getServiceBasicInfo(@RequestParam Long id) {
//        return ServerResponseEntity.success(serviceGoodsService.getServiceGoodsBasicInfo(id));
//    }

    /**
     * tutor 获取自己的服务列表，不做分页
     */
    @GetMapping("/list-by-tutor")
    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceGoodsBasicInfoByTutorId(@RequestParam Long tutorId) {
        return serviceGoodsService.getServiceGoodsBasicInfoByTutorId(tutorId, ServiceGoodsStatusConstant.ON_SALE);
    }

    @GetMapping("/home-recommend")
    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getHomeRecommendServiceGoods(@RequestParam String businessType) {
        return serviceGoodsService.getHomeRecommendServiceGoods(BusinessTypeConstant.getValueByName(businessType));
    }

    @GetMapping("/service-page")
    public ServerResponseEntity<PageVO<ServiceGoodsBasicInfoVO>> getServicePages(@Valid PageDTO pageDTO, ServiceGoodsQueryDTO serviceGoodsQueryDTO) {

        return ServerResponseEntity.success(serviceGoodsService.getServiceGoodsPages(pageDTO, serviceGoodsQueryDTO));
    }

    @GetMapping("/list-by-course-category-and-business-type")
    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceGoodsByCourseCategoryAndBusinessType(@RequestParam Long courseCategoryId, @RequestParam String businessType) {
        return serviceGoodsService.getServiceGoodsByCourseCategoryAndBusinessType(courseCategoryId, businessType);
    }

    @GetMapping("/price-package")
    public ServerResponseEntity<Map<String, ServicePricePackageVO>> getServicePricePackage(@RequestParam Long serviceGoodsId) {
        return serviceGoodsService.getServicePricePackage(serviceGoodsId);
    }

    @GetMapping("/service-statistics")
    public ServerResponseEntity<ServiceRateVO> getRateByServiceGoodsId(@RequestParam Long serviceGoodsId) {
        return serviceGoodsService.getServiceRateStatistics(serviceGoodsId);
    }
}
