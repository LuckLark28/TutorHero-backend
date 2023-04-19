package com.seahigh.tutorheroes.service.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.feign.TutorFeignClient;
import com.seahigh.tutorheroes.service.DTO.ApplicationExtraFieldsDTO;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsDTO;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsQueryDTO;
import com.seahigh.tutorheroes.service.VO.ApplicationServicePricePackageVO;
import com.seahigh.tutorheroes.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.service.VO.ServiceGoodsVO;
import com.seahigh.tutorheroes.service.VO.ServicePricePackageVO;
import com.seahigh.tutorheroes.service.access.PricePackageFieldAccess;
import com.seahigh.tutorheroes.service.access.ServiceGoodsAccess;
import com.seahigh.tutorheroes.service.access.ServicePricePackageAccess;
import com.seahigh.tutorheroes.service.constant.BusinessTypeConstant;
import com.seahigh.tutorheroes.service.constant.PricePackageTypeConstant;
import com.seahigh.tutorheroes.service.constant.ServiceGoodsStatusConstant;
import com.seahigh.tutorheroes.service.model.PricePackageField;
import com.seahigh.tutorheroes.service.model.ServiceGoods;
import com.seahigh.tutorheroes.service.model.ServicePricePackage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/4/17
 * @description
 */
@Service
@Slf4j
public class ServiceGoodsService {
    @Resource
    private ServiceGoodsAccess serviceGoodsAccess;

    @Resource
    private ServicePricePackageAccess servicePricePackageAccess;

    @Resource
    private PricePackageFieldAccess pricePackageFieldAccess;

    @Resource
    private TutorFeignClient tutorFeignClient;

    @Resource
    private UniversityFeignClient universityFeignClient;

    @Transactional
    public ServerResponseEntity<String> saveNewService(ServiceGoodsDTO serviceGoodsDTO) {
        Integer businessTypeValue = BusinessTypeConstant.getValueByName(serviceGoodsDTO.getBusinessType());
        ServiceGoods serviceGoods = BeanUtil.copyProperties(serviceGoodsDTO, ServiceGoods.class, "businessType");
        serviceGoods.setBusinessType(businessTypeValue);
        serviceGoods.setImages(String.join(",", serviceGoodsDTO.getImages()));
        serviceGoods.setSearchTags(String.join(",", serviceGoodsDTO.getSearchTags()));
        serviceGoodsAccess.insert(serviceGoods);

        // 这个 for 循环，最多执行3次，所以在 for 循环里面请求数据库了
        serviceGoodsDTO.getPricePackage().forEach((key, value) -> {
            ServicePricePackage servicePricePackage = BeanUtil.copyProperties(value, ServicePricePackage.class);
            servicePricePackage.setType(PricePackageTypeConstant.getValueByName(key));
            servicePricePackage.setServiceGoodsId(serviceGoods.getId());
            Long pricePackageId = servicePricePackageAccess.insert(servicePricePackage);
            if (Objects.equals(businessTypeValue, BusinessTypeConstant.APPLICATION)) {
                ApplicationExtraFieldsDTO applicationExtraFieldsDTO = BeanUtil.copyProperties(value, ApplicationExtraFieldsDTO.class);
                Map<String, Object> extraFieldsMap = BeanUtil.beanToMap(applicationExtraFieldsDTO, false, true);
                List<PricePackageField> pricePackageFields = new ArrayList<>();
                extraFieldsMap.forEach((k, v) -> {
                    PricePackageField pricePackageField = new PricePackageField();
                    pricePackageField.setPricePackageId(pricePackageId);
                    pricePackageField.setFieldCode(k);
                    pricePackageField.setFieldValue(v.toString());
                    pricePackageFields.add(pricePackageField);
                });
                pricePackageFieldAccess.insertBatch(pricePackageFields);
            }
        });
        return ServerResponseEntity.success(serviceGoods.getId().toString());
    }

    public ServerResponseEntity<ServiceGoodsVO> getServiceGoods(Long id) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        ServiceGoodsVO serviceGoodsVO = BeanUtil.copyProperties(serviceGoods, ServiceGoodsVO.class);
        serviceGoodsVO.setImages(Arrays.asList(serviceGoods.getImages().split(",")));
        serviceGoodsVO.setSearchTags(Arrays.asList(serviceGoods.getSearchTags().split(",")));
        serviceGoodsVO.setBusinessType(BusinessTypeConstant.getNameByValue(serviceGoods.getBusinessType()));

        Map<String, ServicePricePackageVO> pricePackages = _getPricePackages(id, serviceGoods.getBusinessType());
        serviceGoodsVO.setPricePackages(pricePackages);

        CourseCategoryVO courseCategoryVO = universityFeignClient.getCourseCategoryById(serviceGoods.getCourseCategoryId()).getData();

        // 从远程服务中获取 tutor 的信息
        ServerResponseEntity<TutorBasicInfoVO> tutorInfo = tutorFeignClient.getTutorBasicInfo(serviceGoods.getTutorId());
        serviceGoodsVO.setTutorBasicInfo(tutorInfo.getData());
        serviceGoodsVO.setCourseCategory(courseCategoryVO);
        return ServerResponseEntity.success(serviceGoodsVO);
    }

    public ServerResponseEntity<String> publishService(Long id) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        if (!serviceGoods.getStatus().equals(ServiceGoodsStatusConstant.NOT_ON_SALE)) {
            return ServerResponseEntity.showFailMsg("服务商品状态异常");
        }

        serviceGoodsAccess.updateServiceGoodsStatus(id, ServiceGoodsStatusConstant.AUDITING);
        return ServerResponseEntity.success("发布成功！");
    }

    public ServerResponseEntity<String> auditPass(Long id) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        if (!serviceGoods.getStatus().equals(ServiceGoodsStatusConstant.AUDITING)) {
            return ServerResponseEntity.showFailMsg("服务商品状态异常");
        }

        serviceGoodsAccess.updateServiceGoodsStatus(id, ServiceGoodsStatusConstant.ON_SALE);
        return ServerResponseEntity.success("审核通过！");
    }

    public ServerResponseEntity<String> auditReject(Long id) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        if (!serviceGoods.getStatus().equals(ServiceGoodsStatusConstant.AUDITING)) {
            return ServerResponseEntity.showFailMsg("服务商品状态异常");
        }
        serviceGoodsAccess.updateServiceGoodsStatus(id, ServiceGoodsStatusConstant.REJECTED);
        return ServerResponseEntity.success("审核驳回！");
    }

    public ServerResponseEntity<PageVO<ServiceGoodsBasicInfoVO>> getServiceGoodsByTutorIdInPage(PageDTO pageDTO, ServiceGoodsQueryDTO queryDTO) {
        Page<ServiceGoods> serviceGoodsPage = serviceGoodsAccess.retrieveServiceGoodsInPage(pageDTO, queryDTO);

        PageVO<ServiceGoodsBasicInfoVO> pageVO = new PageVO<>();
        pageVO.setTotal(serviceGoodsPage.getTotal());
        pageVO.setCurrent(serviceGoodsPage.getCurrent());

        List<ServiceGoods> records = serviceGoodsPage.getRecords();
        if (records.size() == 0) {
            pageVO.setList(Collections.emptyList());
            return ServerResponseEntity.success(pageVO);
        }

        List<ServiceGoodsBasicInfoVO> serviceGoodsBasicInfoVOS = _mapServiceGoodsToServiceGoodsBasicInfoVO(records);

        pageVO.setList(serviceGoodsBasicInfoVOS);

        return ServerResponseEntity.success(pageVO);
    }

    public ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceGoodsBasicInfoByTutorId(Long tutorId) {
        List<ServiceGoods> serviceGoods = serviceGoodsAccess.retrieveServiceGoodsByTutorId(tutorId);
        if (serviceGoods.size() == 0) {
            return ServerResponseEntity.success(Collections.emptyList());
        }

        List<ServiceGoodsBasicInfoVO> serviceGoodsBasicInfoVOS = _mapServiceGoodsToServiceGoodsBasicInfoVO(serviceGoods);

        return ServerResponseEntity.success(serviceGoodsBasicInfoVOS);
    }

    private List<ServiceGoodsBasicInfoVO> _mapServiceGoodsToServiceGoodsBasicInfoVO(List<ServiceGoods> serviceGoods) {
        List<Long> serviceGoodsIds = serviceGoods.stream().map(ServiceGoods::getId).collect(Collectors.toList());
        List<Long> courseCategoryIds = serviceGoods.stream().map(ServiceGoods::getCourseCategoryId).collect(Collectors.toList());
        Map<Long, BigDecimal> basicPackagesMap = _getBasicPackageByServiceGoodsIds(serviceGoodsIds);
        Map<Long, String> courseCategoryMap = _getCourseCategoryByServiceGoodsIds(courseCategoryIds);

        List<ServiceGoodsBasicInfoVO> serviceGoodsBasicInfoVOS = new ArrayList<>();
        serviceGoods.forEach(e -> {
            ServiceGoodsBasicInfoVO serviceGoodsBasicInfoVO = new ServiceGoodsBasicInfoVO();
            serviceGoodsBasicInfoVO.setStatus(e.getStatus());
            serviceGoodsBasicInfoVO.setTitle(e.getTitle());
            serviceGoodsBasicInfoVO.setId(e.getId());
            serviceGoodsBasicInfoVO.setImage(e.getImages().split(",")[0]);
            serviceGoodsBasicInfoVO.setPrice(basicPackagesMap.get(e.getId()).toString());
            serviceGoodsBasicInfoVO.setCourseCategoryChineseName(courseCategoryMap.get(e.getCourseCategoryId()));
            serviceGoodsBasicInfoVOS.add(serviceGoodsBasicInfoVO);
        });
        return serviceGoodsBasicInfoVOS;
    }

    private Map<Long, String> _getCourseCategoryByServiceGoodsIds(List<Long> courseCategoryIds) {
        // 获得 course category 的名称
        List<CourseCategoryVO> courseCategories = universityFeignClient.getCourseCategoriesByIds(courseCategoryIds).getData();
        return courseCategories.stream().collect(Collectors.toMap(CourseCategoryVO::getId, CourseCategoryVO::getChineseName));
    }

    private Map<Long, BigDecimal> _getBasicPackageByServiceGoodsIds(List<Long> serviceGoodsIds) {
        // 获得 basic package 的报价
        List<ServicePricePackage> basicPackages = servicePricePackageAccess.retrieveBasicPricePackagesByServiceGoodsIds(serviceGoodsIds);
        return basicPackages.stream().collect(Collectors.toMap(ServicePricePackage::getServiceGoodsId, ServicePricePackage::getPrice));
    }

    /**
     * 拿到对应 Service Goods 的 price package
     * @param serviceGoodsId 服务商品的 id
     * @return price package 的映射 key 是 basic、standard、premium，value 是 price package 的 VO
     */
    private Map<String, ServicePricePackageVO> _getPricePackages(Long serviceGoodsId, Integer businessType) {
        // 获得 price package
        List<ServicePricePackage> servicePricePackages = servicePricePackageAccess.retrievePricePackagesByServiceGoodsId(serviceGoodsId);
        List<Long> pricePackageIds = servicePricePackages.stream().map(ServicePricePackage::getId).collect(Collectors.toList());
        List<PricePackageField> pricePackageFields = pricePackageFieldAccess.retrievePricePackageFieldsByPricePackageIds(pricePackageIds);
        Map<Long, Map<String, String>> pricePackageFieldsMap = pricePackageFields.stream().collect(Collectors.groupingBy(PricePackageField::getPricePackageId, Collectors.toMap(PricePackageField::getFieldCode, PricePackageField::getFieldValue)));

        Map<String, ServicePricePackageVO> pricePackages = new HashMap<>();
        servicePricePackages.forEach(e -> {
            if (BusinessTypeConstant.APPLICATION.equals(businessType)) {
                ApplicationServicePricePackageVO applicationServicePricePackageVO = BeanUtil.mapToBean(pricePackageFieldsMap.get(e.getId()), ApplicationServicePricePackageVO.class, false);
                BeanUtil.copyProperties(e, applicationServicePricePackageVO);
                pricePackages.put(PricePackageTypeConstant.getNameByValue(e.getType()), applicationServicePricePackageVO);
            } else if (BusinessTypeConstant.TUTORIAL.equals(businessType)) {
//                pricePackages.put(PricePackageTypeEnum.getNameByValue(e.getType()), BeanUtil.copyProperties(e, CourseServicePricePackageVO.class));
            } else if (BusinessTypeConstant.HOMEWORK.equals(businessType)) {
//                pricePackages.put(PricePackageTypeEnum.getNameByValue(e.getType()), BeanUtil.copyProperties(e, ServicePricePackageVO.class));
            }
        });
        return pricePackages;
    }
}
