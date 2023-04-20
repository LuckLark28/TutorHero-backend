package com.seahigh.tutorheroes.service.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.CompareUtils;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.feign.TutorFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.service.DTO.ApplicationExtraFieldsDTO;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsDTO;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsQueryDTO;
import com.seahigh.tutorheroes.service.DTO.ServicePricePackageDTO;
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

    private final String[] serviceGoodsModifiableFields = {"title", "description", "courseCategoryId", "images", "video", "searchTags", "businessType"};

    private final String[] servicePricePackageModifiableFields = {"name", "detail", "deliveryTime", "price"};

    private final String[] applicationServicePriceExtraFields = {"personalStatementCount", "resumeCount", "recommendLetterCount", "researchProposalCount", "includingDraft", "revisionTimes", "country", "degree"};

    private final String[] tutorialServicePriceExtraFields = {"lessonCount", "includingPlayback", "isFreeAnswer", "isCustomize", "isExplainQuestion"};

    private final String[] homeworkServicePriceExtraFields = {"homeworkCount", "includingOriginal", "includingTutorial", "revisionTimes"};

    /**
     * 新增服务商品
     * @param serviceGoodsDTO 前端传进来的服务商品信息
     * @return 新增成功的服务商品的 id
     */
    @Transactional
    public ServerResponseEntity<String> saveNewServiceGoods(ServiceGoodsDTO serviceGoodsDTO) {
        // 1. 保存服务商品的基本信息
        ServiceGoods serviceGoods = _mapDTOToServiceGoods(serviceGoodsDTO);
        serviceGoodsAccess.insert(serviceGoods);

        // 2. 保存 price package
        // 这个 for 循环，最多执行3次，所以在 for 循环里面请求数据库了
        serviceGoodsDTO.getPricePackage().forEach((key, value) -> {
            ServicePricePackage servicePricePackage = _mapDTOToServicePricePackage(value, key, serviceGoods.getId());
            Long pricePackageId = servicePricePackageAccess.insert(servicePricePackage);

            // 3. 保存不同业务的 price package 的 extra fields
            List<PricePackageField> pricePackageFields = _mapServicePricePackageDTOToPricePackageFields(value, serviceGoods.getBusinessType(), pricePackageId);
            pricePackageFieldAccess.insertBatch(pricePackageFields);
        });
        return ServerResponseEntity.success(serviceGoods.getId().toString());
    }

    @Transactional
    public ServerResponseEntity<String> updateServiceGoods(ServiceGoodsDTO serviceGoodsDTO) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(serviceGoodsDTO.getId());
        if (!Objects.equals(serviceGoods.getTutorId(), AuthUserContext.get().getId()) || !Objects.equals(AuthUserContext.get().getSysType(), SystemTypeEnum.WEB.value())) {
            return ServerResponseEntity.showFailMsg("你没有权限");
        }
        // 1. 修改 ServiceGoods 表
        ServiceGoods passedInServiceGoods = BeanUtil.copyProperties(serviceGoodsDTO, ServiceGoods.class);
        List<String> differentFields = CompareUtils.checkFieldsEqual(serviceGoods, passedInServiceGoods, serviceGoodsModifiableFields);
        if (differentFields.size() > 0) {
            log.info("serviceGoods 有值改变了");
            serviceGoodsAccess.updateServiceGoodsById(passedInServiceGoods, serviceGoodsModifiableFields);
        }

        // 2. 修改 PricePackage 表
        _updatePricePackage(serviceGoodsDTO);

        return ServerResponseEntity.success("修改成功");

    }

    private void _updatePricePackage(ServiceGoodsDTO serviceGoodsDTO) {
        List<ServicePricePackage> servicePricePackages = servicePricePackageAccess.retrievePricePackagesByServiceGoodsId(serviceGoodsDTO.getId());
        Map<String, ServicePricePackageDTO> passedInPricePackages = serviceGoodsDTO.getPricePackage();
        List<ServicePricePackage> changedPricePackages = new ArrayList<>();
        List<ServicePricePackage> deletedPricePackages = new ArrayList<>();
        List<ServicePricePackage> newAddedPricePackages = new ArrayList<>();

        if (servicePricePackages.size() == passedInPricePackages.size()) {
            // packages 的数量相等 只有修改的逻辑
            for (ServicePricePackage servicePricePackage : servicePricePackages) {
                ServicePricePackageDTO passedInPricePackageDTO = passedInPricePackages.get(PricePackageTypeConstant.getNameByValue(servicePricePackage.getType()));
                ServicePricePackage passedInPricePackage = BeanUtil.copyProperties(passedInPricePackageDTO, ServicePricePackage.class);
                if (CompareUtils.checkFieldsEqual(servicePricePackage, passedInPricePackage, servicePricePackageModifiableFields).size() > 0) {
                    log.info(passedInPricePackage.getType() + " pricePackage 有值改变了");
                    changedPricePackages.add(passedInPricePackage);
                }
            }
        } else {
            // 有可能也修改了 basic 的 package
            ServicePricePackageDTO passedInBasicPackageDTO = passedInPricePackages.get("basic");
            ServicePricePackage passedInBasicPackage = BeanUtil.copyProperties(passedInBasicPackageDTO, ServicePricePackage.class);
            if (CompareUtils.checkFieldsEqual(servicePricePackages.get(0), passedInBasicPackage, servicePricePackageModifiableFields).size() > 0) {
                log.info(passedInBasicPackage.getType() + " pricePackage 有值改变了");
                changedPricePackages.add(passedInBasicPackage);
            }
            if (servicePricePackages.size() > passedInPricePackages.size()) {
                // 用户删除了 standard 和 premium 的 package
                deletedPricePackages.add(servicePricePackages.get(1));
                deletedPricePackages.add(servicePricePackages.get(2));
            } else {
                // 用户新增了 standard 和 premium 的 package
                newAddedPricePackages.add(BeanUtil.copyProperties(passedInPricePackages.get("standard"), ServicePricePackage.class));
                newAddedPricePackages.add(BeanUtil.copyProperties(passedInPricePackages.get("premium"), ServicePricePackage.class));
            }
        }

        // 修改 pricePackage
        for (ServicePricePackage changedPricePackage : changedPricePackages) {
            servicePricePackageAccess.updateById(changedPricePackage, servicePricePackageModifiableFields);
        }
        // 删除 pricePackage
        if (!deletedPricePackages.isEmpty()) {
            servicePricePackageAccess.deleteBatchByIds(deletedPricePackages.stream().map(ServicePricePackage::getId).collect(Collectors.toList()));
        }
        // 新增 pricePackage
        for (ServicePricePackage newAddedPricePackage : newAddedPricePackages) {
            servicePricePackageAccess.insert(newAddedPricePackage);
        }

        // 修改 pricePackage 的 extra fields
        _updatePricePackageExtraFields(serviceGoodsDTO, changedPricePackages, deletedPricePackages, newAddedPricePackages);
    }

    private void _updatePricePackageExtraFields(ServiceGoodsDTO serviceGoodsDTO, List<ServicePricePackage> changedPricePackages, List<ServicePricePackage> deletedPricePackages, List<ServicePricePackage> newAddedPricePackages) {
        if (!deletedPricePackages.isEmpty()) {
            // 删除 pricePackage 的 extra fields
            pricePackageFieldAccess.deleteBatchByPricePackageIds(deletedPricePackages.stream().map(ServicePricePackage::getId).collect(Collectors.toList()));
        }

        List<PricePackageField> pricePackageFields = pricePackageFieldAccess.retrievePricePackageFieldsByPricePackageIds(changedPricePackages.stream().map(ServicePricePackage::getId).collect(Collectors.toList()));
        Map<Long, Map<String, String>> pricePackageFieldsMap = pricePackageFields.stream().collect(Collectors.groupingBy(PricePackageField::getPricePackageId, Collectors.toMap(PricePackageField::getFieldCode, PricePackageField::getFieldValue)));

        for (ServicePricePackage changedPricePackage : changedPricePackages) {
            ServicePricePackageDTO passedInServicePricePackageDTO = serviceGoodsDTO.getPricePackage().get(PricePackageTypeConstant.getNameByValue(changedPricePackage.getType()));
            Map<String, String> pricePackageFieldMap = pricePackageFieldsMap.get(changedPricePackage.getId());
            ServicePricePackageDTO servicePricePackageDTO = BeanUtil.mapToBean(pricePackageFieldMap, ServicePricePackageDTO.class, true, null);
            List<String> differentFields = new ArrayList<>();
            if (Objects.equals(BusinessTypeConstant.getValueByName(serviceGoodsDTO.getBusinessType()), (BusinessTypeConstant.APPLICATION))) {
                differentFields = CompareUtils.checkFieldsEqual(passedInServicePricePackageDTO, servicePricePackageDTO, applicationServicePriceExtraFields);
            } else if (Objects.equals(BusinessTypeConstant.getValueByName(serviceGoodsDTO.getBusinessType()), (BusinessTypeConstant.TUTORIAL))) {
                differentFields = CompareUtils.checkFieldsEqual(passedInServicePricePackageDTO, servicePricePackageDTO, tutorialServicePriceExtraFields);
            } else if (Objects.equals(BusinessTypeConstant.getValueByName(serviceGoodsDTO.getBusinessType()), (BusinessTypeConstant.HOMEWORK))) {
                differentFields = CompareUtils.checkFieldsEqual(passedInServicePricePackageDTO, servicePricePackageDTO, homeworkServicePriceExtraFields);
            }
            if (differentFields.size() > 0) {
                List<PricePackageField> toChange = new ArrayList<>();
                differentFields.forEach(e -> {
                    PricePackageField pricePackageField = new PricePackageField();
                    pricePackageField.setPricePackageId(changedPricePackage.getId());
                    pricePackageField.setFieldCode(e);
                    pricePackageField.setFieldValue(BeanUtil.getFieldValue(passedInServicePricePackageDTO, e).toString());
                    pricePackageFieldAccess.updateFieldByPricePackageIdAndFieldCode(pricePackageField);
                });
            }
        }

        if (!newAddedPricePackages.isEmpty()) {
            // 新增 pricePackage 的 extra fields
            List<PricePackageField> newPricePackageFields = new ArrayList<>();
            for (ServicePricePackage newAddedPricePackage : newAddedPricePackages) {
                ServicePricePackageDTO servicePricePackageDTO = serviceGoodsDTO.getPricePackage().get(PricePackageTypeConstant.getNameByValue(newAddedPricePackage.getType()));
                List<PricePackageField> pricePackageFieldList = _mapServicePricePackageDTOToPricePackageFields(servicePricePackageDTO, newAddedPricePackage.getType(), newAddedPricePackage.getId());
                newPricePackageFields.addAll(pricePackageFieldList);
            }
            pricePackageFieldAccess.insertBatch(newPricePackageFields);
        }

    }

    public ServerResponseEntity<ServiceGoodsVO> getServiceGoods(Long id) {
        // 1. 拿到 serviceGoods 的基本信息
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        ServiceGoodsVO serviceGoodsVO = _mapServiceGoodsToVO(serviceGoods);

        // 2. 拿到 price package
        Map<String, ServicePricePackageVO> pricePackages = _getPricePackages(id, serviceGoods.getBusinessType());
        serviceGoodsVO.setPricePackages(pricePackages);

        // 3. 从远程服务中获取 courseCategory
        CourseCategoryVO courseCategoryVO = universityFeignClient.getCourseCategoryById(serviceGoods.getCourseCategoryId()).getData();
        serviceGoodsVO.setCourseCategory(courseCategoryVO);

        // 3. 从远程服务中获取 tutor
        ServerResponseEntity<TutorBasicInfoVO> tutorInfo = tutorFeignClient.getTutorBasicInfo(serviceGoods.getTutorId());
        serviceGoodsVO.setTutorBasicInfo(tutorInfo.getData());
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

    // region 私有方法 DTO 转 Model

    /**
     * 将 ServiceGoodsDTO 转换为 ServiceGoods
     * @param serviceGoodsDTO 传入的 ServiceGoodsDTO
     * @return 转换后的 ServiceGoods
     */
    private ServiceGoods _mapDTOToServiceGoods(ServiceGoodsDTO serviceGoodsDTO) {
        Integer businessTypeValue = BusinessTypeConstant.getValueByName(serviceGoodsDTO.getBusinessType());
        serviceGoodsDTO.setBusinessType(businessTypeValue.toString());
        ServiceGoods serviceGoods = BeanUtil.copyProperties(serviceGoodsDTO, ServiceGoods.class);
        serviceGoods.setImages(String.join(",", serviceGoodsDTO.getImages()));
        serviceGoods.setSearchTags(String.join(",", serviceGoodsDTO.getSearchTags()));
        return serviceGoods;
    }

    /**
     * 把 ServicePricePackageDTO 转换成 ServicePricePackage
     * @param value ServicePricePackageDTO 对象
     * @param type 服务商品类型, basic, standard, premium
     * @param serviceGoodsId 对应 服务商品id
     * @return ServicePricePackage
     */
    private ServicePricePackage _mapDTOToServicePricePackage(ServicePricePackageDTO value, String type, Long serviceGoodsId) {
        ServicePricePackage servicePricePackage = BeanUtil.copyProperties(value, ServicePricePackage.class);
        servicePricePackage.setType(PricePackageTypeConstant.getValueByName(type));
        servicePricePackage.setServiceGoodsId(serviceGoodsId);
        return servicePricePackage;
    }

    /**
     * 把 ServicePricePackageDTO 里面根据不同的 businessType 会不同的字段 转换成 List<PricePackageField>
     * @param value ServicePricePackageDTO 对象
     * @param businessTypeValue 服务商品类型, @see BusinessTypeConstant
     * @param pricePackageId 对应服务商品报价的id
     * @return List<PricePackageField>
     */
    private List<PricePackageField> _mapServicePricePackageDTOToPricePackageFields(ServicePricePackageDTO value, Integer businessTypeValue, Long pricePackageId) {
        List<PricePackageField> pricePackageFields = new ArrayList<>();
        if (Objects.equals(businessTypeValue, BusinessTypeConstant.APPLICATION)) {
            // 先转 ApplicationExtraFieldsDTO, 筛选字段，再转成 map
            ApplicationExtraFieldsDTO applicationExtraFieldsDTO = BeanUtil.copyProperties(value, ApplicationExtraFieldsDTO.class);
            Map<String, Object> extraFieldsMap = BeanUtil.beanToMap(applicationExtraFieldsDTO, false, true);
            // 这里的 country 和 degree 是数组，需要转成字符串
            extraFieldsMap.put("country", String.join(",", applicationExtraFieldsDTO.getCountry()));
            extraFieldsMap.put("degree", String.join(",", applicationExtraFieldsDTO.getDegree()));
            // 这里的 extraFieldsMap 是一个 map，key 是字段名，value 是字段值
            extraFieldsMap.forEach((k, v) -> {
                PricePackageField pricePackageField = new PricePackageField();
                pricePackageField.setPricePackageId(pricePackageId);
                pricePackageField.setFieldCode(k);
                pricePackageField.setFieldValue(v.toString());
                pricePackageFields.add(pricePackageField);
            });

        }
        return pricePackageFields;
    }

    // endregion

    // region 私有方法 Model 转 VO

    private ServiceGoodsVO _mapServiceGoodsToVO(ServiceGoods serviceGoods) {
        ServiceGoodsVO serviceGoodsVO = BeanUtil.copyProperties(serviceGoods, ServiceGoodsVO.class);
        serviceGoodsVO.setImages(Arrays.asList(serviceGoods.getImages().split(",")));
        serviceGoodsVO.setSearchTags(Arrays.asList(serviceGoods.getSearchTags().split(",")));
        serviceGoodsVO.setBusinessType(BusinessTypeConstant.getNameByValue(serviceGoods.getBusinessType()));
        return serviceGoodsVO;
    }

    private List<ServiceGoodsBasicInfoVO> _mapServiceGoodsToServiceGoodsBasicInfoVO(List<ServiceGoods> serviceGoods) {
        List<ServiceGoodsBasicInfoVO> serviceGoodsBasicInfoVOS = new ArrayList<>();

        // 获得 basic package 的报价
        List<Long> serviceGoodsIds = serviceGoods.stream().map(ServiceGoods::getId).collect(Collectors.toList());
        List<ServicePricePackage> basicPackages = servicePricePackageAccess.retrieveBasicPricePackagesByServiceGoodsIds(serviceGoodsIds);
        Map<Long, BigDecimal> basicPackagesMap = basicPackages.stream().collect(Collectors.toMap(ServicePricePackage::getServiceGoodsId, ServicePricePackage::getPrice));

        // // 获得 course category 的名称
        List<Long> courseCategoryIds = serviceGoods.stream().map(ServiceGoods::getCourseCategoryId).collect(Collectors.toList());
        List<CourseCategoryVO> courseCategories = universityFeignClient.getCourseCategoriesByIds(courseCategoryIds).getData();
        Map<Long, String> courseCategoryMap = courseCategories.stream().collect(Collectors.toMap(CourseCategoryVO::getId, CourseCategoryVO::getChineseName));

        serviceGoods.forEach(e -> {
            ServiceGoodsBasicInfoVO serviceGoodsBasicInfoVO = BeanUtil.copyProperties(e, ServiceGoodsBasicInfoVO.class);
            serviceGoodsBasicInfoVO.setImage(e.getImages().split(",")[0]);
            serviceGoodsBasicInfoVO.setPrice(basicPackagesMap.get(e.getId()).toString());
            serviceGoodsBasicInfoVO.setCourseCategoryChineseName(courseCategoryMap.get(e.getCourseCategoryId()));
            serviceGoodsBasicInfoVOS.add(serviceGoodsBasicInfoVO);
        });
        return serviceGoodsBasicInfoVOS;
    }

    // endregion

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
                ApplicationServicePricePackageVO applicationServicePricePackageVO = BeanUtil.mapToBean(pricePackageFieldsMap.get(e.getId()), ApplicationServicePricePackageVO.class, true, null);
                BeanUtil.copyProperties(e, applicationServicePricePackageVO);
                applicationServicePricePackageVO.setCountry(pricePackageFieldsMap.get(e.getId()).get("country").split(","));
                applicationServicePricePackageVO.setDegree(pricePackageFieldsMap.get(e.getId()).get("degree").split(","));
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
