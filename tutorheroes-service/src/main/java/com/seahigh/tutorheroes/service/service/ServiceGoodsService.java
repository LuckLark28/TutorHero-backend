package com.seahigh.tutorheroes.service.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.common.utils.CompareUtils;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.business.DTO.ServiceGoodsNotificationDTO;
import com.seahigh.tutorheroes.remote.business.feign.WechatRobotClient;
import com.seahigh.tutorheroes.remote.service.DTO.ServiceRateStatisticsDTO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceRateVO;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.feign.CourseCategoryFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.VO.TutorEducationVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.TutorFeignClient;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.service.DTO.*;
import com.seahigh.tutorheroes.service.VO.*;
import com.seahigh.tutorheroes.service.access.PricePackageFieldAccess;
import com.seahigh.tutorheroes.service.access.ServiceGoodsAccess;
import com.seahigh.tutorheroes.service.access.ServicePricePackageAccess;
import com.seahigh.tutorheroes.service.access.ServiceRateStatisticsAccess;
import com.seahigh.tutorheroes.service.constant.DefaultServiceGoodsConstant;
import com.seahigh.tutorheroes.service.constant.PricePackageConstant;
import com.seahigh.tutorheroes.service.constant.ServiceGoodsStatusConstant;
import com.seahigh.tutorheroes.service.model.PricePackageField;
import com.seahigh.tutorheroes.service.model.ServiceGoods;
import com.seahigh.tutorheroes.service.model.ServicePricePackage;
import com.seahigh.tutorheroes.service.model.ServiceRateStatistics;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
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
    private UserFeignClient userFeignClient;
    @Resource
    private CourseCategoryFeignClient courseCategoryFeignClient;
    @Resource
    private ServiceRateStatisticsAccess serviceRateStatisticsAccess;
    @Resource
    private WechatRobotClient wechatRobotClient;

    private final String[] serviceGoodsModifiableFields = {"title", "description", "courseCategoryId", "images", "searchTags"};

    private final String[] servicePricePackageModifiableFields = {"detail", "deliveryTime", "price"};

    private final String[] applicationServicePriceExtraFields = {"personalStatementCount", "resumeCount", "recommendLetterCount", "researchProposalCount", "includingDraft", "revisionTimes", "country", "degree"};

    private final String[] tutorialServicePriceExtraFields = {"lessonCount", "includingPlayback", "isFreeAnswer", "isCustomize", "isExplainQuestion"};

    private final String[] homeworkServicePriceExtraFields = {"homeworkCount", "includingOriginal", "includingTutorial", "revisionTimes"};

    /**
     * 新增服务商品
     * @param serviceGoodsDTO 前端传进来的服务商品信息
     * @return 新增成功的服务商品的 id
     */
    @Transactional(rollbackFor = Exception.class)
    public Long saveNewServiceGoods(ServiceGoodsDTO serviceGoodsDTO) {
        log.info("ServiceGoodsService#saveNewServiceGoods, serviceGoodsDTO: {}", serviceGoodsDTO);
        // 1. 新建服务商品的基本信息
        ServiceGoods serviceGoods = _mapDTOToServiceGoods(serviceGoodsDTO);
        log.info("新增服务商品的基本信息: {}", serviceGoods);
        serviceGoodsAccess.insert(serviceGoods);

        // 2. 新建 price package
        // 这个 for 循环，最多执行3次，所以在 for 循环里面请求数据库了
        serviceGoodsDTO.getPricePackage().forEach((key, value) -> {
            ServicePricePackage servicePricePackage = _mapDTOToServicePricePackage(value, key, serviceGoods.getId());
            log.info("新增服务商品的 price package: {}", servicePricePackage);
            Long pricePackageId = servicePricePackageAccess.insert(servicePricePackage);

            // 3. 保存不同业务的 price package 的 extra fields
            log.info("新增服务商品的 price package 的 extra fields: {}", value);
            List<PricePackageField> pricePackageFields = _mapServicePricePackageDTOToPricePackageFields(value, serviceGoods.getBusinessType(), pricePackageId);
            pricePackageFieldAccess.insertBatch(pricePackageFields);
        });

        // 3. 新建商品的数据统计
        ServiceRateStatistics serviceRateStatistics = ServiceRateStatistics.builder()
                .tutorId(AuthUserContext.get().getId())
                .businessType(serviceGoods.getBusinessType()).build();
        serviceRateStatistics.setId(serviceGoods.getId());
        serviceRateStatisticsAccess.createNew(serviceRateStatistics);
        return serviceGoods.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateServiceGoods(ServiceGoodsDTO serviceGoodsDTO) {
        log.info("ServiceGoodsService#updateServiceGoods, serviceGoodsDTO: {}", serviceGoodsDTO);
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(serviceGoodsDTO.getId());
        log.info("数据库里的 serviceGoods: {}", serviceGoods);
        if (!Objects.equals(serviceGoods.getTutorId(), AuthUserContext.get().getId())) {
            log.info("用户没有权限修改他人的信息，正常返回");
            throw new TutorHeroesException("你没有权限!");
        }
        // 1. 修改 ServiceGoods 表
        ServiceGoods passedInServiceGoods = _mapDTOToServiceGoods(serviceGoodsDTO);
        List<String> differentFields = CompareUtils.checkFieldsEqual(serviceGoods, passedInServiceGoods, serviceGoodsModifiableFields);
        boolean serviceGoodsChanged = false;
        if (differentFields.size() > 0) {
            log.info("改变的字段: {}\n 以及他们的值: {}", differentFields, passedInServiceGoods);
            serviceGoodsAccess.updateServiceGoodsById(passedInServiceGoods, serviceGoodsModifiableFields);
            serviceGoodsChanged = true;
        }
        log.info("修改 ServiceGoods 表 结束");

        // 2. 修改 PricePackage 表
        Boolean pricePackageChanged = _updatePricePackage(serviceGoodsDTO);

        if (serviceGoodsChanged || pricePackageChanged) {
            serviceGoodsAccess.updateServiceGoodsStatus(serviceGoodsDTO.getId(), ServiceGoodsStatusConstant.DRAFT);
        }
    }

    public void backstageUpdateServiceGoods(ServiceGoodsDTO serviceGoodsDTO) {
        ServiceGoods serviceGoods = new ServiceGoods();
        serviceGoods.setId(serviceGoodsDTO.getId());
        serviceGoods.setTitle(serviceGoodsDTO.getTitle());
        serviceGoods.setDescription(serviceGoodsDTO.getDescription());
        serviceGoods.setImages(String.join(",", serviceGoodsDTO.getImages()));
        serviceGoodsAccess.updateServiceGoodsById(serviceGoods);
    }

    /**
     * 获取 serviceGoods 的所有信息，除了 tutor，tutor 的信息额外请求，因为展示 serviceGoods 的详细信息，只会单个调用
     * @param id servideGoods 的 id
     * @return serviceGoods 的所有信息，除了 tutor
     */
    public ServiceGoodsVO getServiceGoods(Long id) {
        // 1. 拿到 serviceGoods 的基本信息
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        ServiceGoodsVO serviceGoodsVO = _mapServiceGoodsToVO(serviceGoods);

        // 2. 拿到 price package
        Map<String, ServicePricePackageVO> pricePackages = _getPricePackages(id, serviceGoods.getBusinessType());
        serviceGoodsVO.setPricePackages(pricePackages);

        // 3. 从远程服务中获取 courseCategory
        CourseCategoryVO courseCategoryVO = courseCategoryFeignClient.getCourseCategoryById(serviceGoods.getCourseCategoryId()).getData();
        serviceGoodsVO.setCourseCategory(courseCategoryVO);

        return serviceGoodsVO;
    }

    public void publishService(Long id) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        if (!serviceGoods.getStatus().equals(ServiceGoodsStatusConstant.DRAFT)) {
            throw new TutorHeroesException("服务商品状态异常");
        }

        serviceGoodsAccess.updateServiceGoodsStatus(id, ServiceGoodsStatusConstant.AUDITING);

        // 发送企业微信通知, 因为需要审核
        ServiceGoodsNotificationDTO serviceGoodsNotificationDTO = BeanUtil.copyProperties(serviceGoods, ServiceGoodsNotificationDTO.class);
        serviceGoodsNotificationDTO.setBusinessType(BusinessTypeConstant.getNameByValue(serviceGoods.getBusinessType()));
        serviceGoodsNotificationDTO.setImageUrl(serviceGoods.getImages().split(",")[0]);
        wechatRobotClient.sendNewGoodsAuditMessage(serviceGoodsNotificationDTO);
    }

    public void auditPass(Long id) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        if (!serviceGoods.getStatus().equals(ServiceGoodsStatusConstant.AUDITING)) {
            throw new TutorHeroesException("服务商品状态异常");
        }

        serviceGoodsAccess.updateServiceGoodsStatus(id, ServiceGoodsStatusConstant.ON_SALE);
    }

    public void auditReject(Long id) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        if (!serviceGoods.getStatus().equals(ServiceGoodsStatusConstant.AUDITING)) {
            throw new TutorHeroesException("服务商品状态异常");
        }
        serviceGoodsAccess.updateServiceGoodsStatus(id, ServiceGoodsStatusConstant.REJECTED);
    }

    public void offSale(Long id) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        if (!serviceGoods.getStatus().equals(ServiceGoodsStatusConstant.ON_SALE)) {
            throw new TutorHeroesException("服务商品状态异常");
        }
        serviceGoodsAccess.updateServiceGoodsStatus(id, ServiceGoodsStatusConstant.VIOLATION);
    }

    public void pause(Long id) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        if (!serviceGoods.getStatus().equals(ServiceGoodsStatusConstant.ON_SALE)) {
            throw new TutorHeroesException("服务商品状态异常");
        }
        serviceGoodsAccess.updateServiceGoodsStatus(id, ServiceGoodsStatusConstant.PAUSED);
    }

    public void onSale(Long id) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        if (!serviceGoods.getStatus().equals(ServiceGoodsStatusConstant.PAUSED)) {
            throw new TutorHeroesException("服务商品状态异常");
        }
        serviceGoodsAccess.updateServiceGoodsStatus(id, ServiceGoodsStatusConstant.ON_SALE);
    }

    public void offSaleTutorServiceGoods(Long tutorId, List<Long> courseCategoryIds) {
        serviceGoodsAccess.offSaleTutorServiceGoods(tutorId, courseCategoryIds);
    }

    public ServiceGoodsBasicInfoVO getServiceGoodsBasicInfo(Long id, boolean includingCourseCategory, boolean includingTutor, boolean includingRate) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(id);
        if (serviceGoods == null) {
            throw new TutorHeroesException("服务商品不存在");
        }
        List<ServiceGoodsBasicInfoVO> serviceGoodsBasicInfoVO = _mapServiceGoodsToServiceGoodsBasicInfoVO(Collections.singletonList(serviceGoods), includingCourseCategory, includingTutor, includingRate);
        return serviceGoodsBasicInfoVO.get(0);
    }

    public List<ServiceGoodsBasicInfoVO> getServiceGoodsBasicInfos(List<Long> ids, boolean includingCourseCategory, boolean includingTutor, boolean includingRate) {
        List<ServiceGoods> serviceGoodsList = serviceGoodsAccess.retrieveServiceGoodsByIds(ids);
        if (serviceGoodsList.size() == 0) {
            return Collections.emptyList();
        }
        return _mapServiceGoodsToServiceGoodsBasicInfoVO(serviceGoodsList, includingCourseCategory, includingTutor, includingRate);
    }

    public PageVO<ServiceGoodsVO> getServiceGoodsInPage(PageDTO pageDTO, BackstageServiceQueryDTO queryDTO) {
        Page<ServiceGoods> serviceGoodsPage = serviceGoodsAccess.retrieveServiceGoodsInPage(pageDTO, queryDTO);

        PageVO<ServiceGoodsVO> pageVO = new PageVO<>();
        pageVO.setTotal(serviceGoodsPage.getTotal());
        pageVO.setCurrent(serviceGoodsPage.getCurrent());

        List<ServiceGoods> records = serviceGoodsPage.getRecords();
        if (records.size() == 0) {
            pageVO.setList(Collections.emptyList());
            return pageVO;
        }

        List<ServiceGoodsVO> serviceGoodsBasicInfoVOS = _mapServiceGoodsToVO(records);
        pageVO.setList(serviceGoodsBasicInfoVOS);
        return pageVO;
    }

    public List<ServiceGoodsBasicInfoVO> getServiceGoodsBasicInfoByTutorId(Long tutorId, Integer status) {
        List<ServiceGoods> serviceGoods = serviceGoodsAccess.retrieveServiceGoodsByTutorIdAndStatus(tutorId, status);
        if (serviceGoods.size() == 0) {
            return Collections.emptyList();
        }
        return _mapServiceGoodsToServiceGoodsBasicInfoVO(serviceGoods, true, false, true);
    }

    public List<ServiceGoodsBasicInfoVO> getHomeRecommendServiceGoods(Integer businessType) {
        log.info("查询首页推荐商品, businessType: {}", businessType);
        List<ServiceGoods> bestServiceGoods = serviceGoodsAccess.retrieveServiceGoodsByStatisticsDesc(businessType, 40);
        List<Long> bestServiceGoodsIds = bestServiceGoods.stream().map(ServiceGoods::getId).collect(Collectors.toList());
//        List<ServiceRateStatistics> serviceRateStatistics = serviceRateStatisticsAccess.retrieveZeroServiceGoodsStatistics(businessType, 100);
//        if (serviceRateStatistics.size() > 0) {
//            List<Long> zeroServiceGoodsIds = serviceRateStatistics.stream().map(ServiceRateStatistics::getId).filter(id -> !bestServiceGoodsIds.contains(id)).collect(Collectors.toList());
//            if (zeroServiceGoodsIds.size() > 0) {
//                bestServiceGoods.addAll(serviceGoodsAccess.retrieveOnSaleServiceGoodsByIds(List.of(RandomUtil.randomEle(zeroServiceGoodsIds), RandomUtil.randomEle(zeroServiceGoodsIds))));
//            }
//        }

        return _mapServiceGoodsToServiceGoodsBasicInfoVO(RandomUtil.randomEleList(bestServiceGoods, 8), true, true, true);
    }

    public PageVO<ServiceGoodsBasicInfoVO> getServiceGoodsPages(PageDTO pageDTO, ServiceGoodsQueryDTO serviceGoodsQueryDTO) {
        if (serviceGoodsQueryDTO.getTutorNickname() != null) {
            List<UserPublicVO> userPublicVOList = userFeignClient.getUserByNickname(serviceGoodsQueryDTO.getTutorNickname()).getData();
            List<Long> userIds = userPublicVOList.stream().filter(UserPublicVO::getIsTutor).map(UserPublicVO::getId).collect(Collectors.toList());
            serviceGoodsQueryDTO.setTutorIds(userIds);
            if (userIds.isEmpty()) {
                PageVO<ServiceGoodsBasicInfoVO> pageVO = new PageVO<>();
                pageVO.setTotal(0L);
                pageVO.setCurrent(1L);
                pageVO.setList(Collections.emptyList());
                return pageVO;
            }
        }

        Page<ServiceGoods> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        Page<ServiceGoods> serviceGoodsPage = serviceGoodsAccess.retrieveServiceGoodsPage(page, serviceGoodsQueryDTO);
        log.info("查询服务商品列表，总数：{}", serviceGoodsPage.getTotal());
        log.info("查询服务商品列表，数据：{}", serviceGoodsPage.getRecords());
        PageVO<ServiceGoodsBasicInfoVO> pageVO = new PageVO<>();
        pageVO.setTotal(serviceGoodsPage.getTotal());
        pageVO.setCurrent(serviceGoodsPage.getCurrent());
        List<ServiceGoods> records = serviceGoodsPage.getRecords();
        List<ServiceGoodsBasicInfoVO> serviceGoodsBasicInfoVOS = _mapServiceGoodsToServiceGoodsBasicInfoVO(records, true, true, true);
        pageVO.setList(serviceGoodsBasicInfoVOS);
        return pageVO;
    }

    public Map<String, ServicePricePackageVO> getServicePricePackage(Long serviceGoodsId) {
        ServiceGoods serviceGoods = serviceGoodsAccess.retrieveServiceGoodsById(serviceGoodsId);
        return _getPricePackages(serviceGoods.getId(), serviceGoods.getBusinessType());
    }

    public ServiceRateVO getServiceRateStatistics(Long serviceGoodsId) {
        ServiceRateStatistics serviceRateStatistics = serviceRateStatisticsAccess.retrieveServiceRateStatisticsByServiceGoodsId(serviceGoodsId);
        return _mapServiceStatisticsToVO(serviceRateStatistics);
    }

    /**
     * 这里处理的逻辑是：
     * 1. 系统默认评价是五星好评，会加上 5 星
     * 2. 如果是系统默认评价，用户可以追评，此时需要先减掉原来的五星好评，再加上真实的追评
     * 3. 如果是用户自己评价，用户不可以追评，此时直接加上真实的评价
     */
    public void updateServiceRateStatistics(ServiceRateStatisticsDTO serviceRateStatisticsDTO) {
        ServiceRateStatistics serviceRateStatistics = serviceRateStatisticsAccess.retrieveServiceRateStatisticsByServiceGoodsId(serviceRateStatisticsDTO.getId());
        if (!serviceRateStatisticsDTO.getIsSecond()) {
            serviceRateStatistics.setTotalRateCount(serviceRateStatistics.getTotalRateCount() + 1);
        } else {
            serviceRateStatistics.setFiveStarCount(serviceRateStatistics.getFiveStarCount() - 1);
            serviceRateStatistics.setBreakdown1Total(serviceRateStatistics.getBreakdown1Total() - 5);
            serviceRateStatistics.setBreakdown2Total(serviceRateStatistics.getBreakdown2Total() - 5);
            serviceRateStatistics.setBreakdown3Total(serviceRateStatistics.getBreakdown3Total() - 5);
        }

        switch (serviceRateStatisticsDTO.getRateStar()) {
            case 1:
                serviceRateStatistics.setOneStarCount(serviceRateStatistics.getOneStarCount() + 1);
                break;
            case 2:
                serviceRateStatistics.setTwoStarCount(serviceRateStatistics.getTwoStarCount() + 1);
                break;
            case 3:
                serviceRateStatistics.setThreeStarCount(serviceRateStatistics.getThreeStarCount() + 1);
                break;
            case 4:
                serviceRateStatistics.setFourStarCount(serviceRateStatistics.getFourStarCount() + 1);
                break;
            case 5:
                serviceRateStatistics.setFiveStarCount(serviceRateStatistics.getFiveStarCount() + 1);
                break;
        }
        serviceRateStatistics.setBreakdown1Total(serviceRateStatistics.getBreakdown1Total() + serviceRateStatisticsDTO.getBreakdown1Star());
        serviceRateStatistics.setBreakdown2Total(serviceRateStatistics.getBreakdown2Total() + serviceRateStatisticsDTO.getBreakdown2Star());
        serviceRateStatistics.setBreakdown3Total(serviceRateStatistics.getBreakdown3Total() + serviceRateStatisticsDTO.getBreakdown3Star());
        serviceRateStatisticsAccess.updateServiceRateStatistics(serviceRateStatistics);
    }

    public List<ServiceRateVO> getServiceRateStatisticsByTutorId(Long tutorId) {
        List<ServiceRateStatistics> serviceRateStatistics = serviceRateStatisticsAccess.retrieveServiceRateStatisticsByTutorId(tutorId);
        return _mapServiceStatisticsToVO(serviceRateStatistics);
    }

    // region 私有方法 DTO 转 Model

    /**
     * 将 ServiceGoodsDTO 转换为 ServiceGoods
     * @param serviceGoodsDTO 传入的 ServiceGoodsDTO
     * @return 转换后的 ServiceGoods
     */
    private ServiceGoods _mapDTOToServiceGoods(ServiceGoodsDTO serviceGoodsDTO) {
        Integer businessTypeValue = BusinessTypeConstant.getValueByName(serviceGoodsDTO.getBusinessType());
        ServiceGoods serviceGoods = BeanUtil.copyProperties(serviceGoodsDTO, ServiceGoods.class, "businessType");
        serviceGoods.setBusinessType(businessTypeValue);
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
        servicePricePackage.setType(PricePackageConstant.getValueByName(type));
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
        Map<String, Object> extraFieldsMap;
        if (Objects.equals(businessTypeValue, BusinessTypeConstant.APPLICATION)) {
            // 先转 ApplicationExtraFieldsDTO, 筛选字段，再转成 map
            ApplicationExtraFieldsDTO applicationExtraFieldsDTO = BeanUtil.copyProperties(value, ApplicationExtraFieldsDTO.class);
            extraFieldsMap = BeanUtil.beanToMap(applicationExtraFieldsDTO, false, true);
            // 这里的 country 和 degree 是数组，需要转成字符串
            extraFieldsMap.put("country", String.join(",", applicationExtraFieldsDTO.getCountry()));
            extraFieldsMap.put("degree", String.join(",", applicationExtraFieldsDTO.getDegree()));
        } else if (Objects.equals(businessTypeValue, BusinessTypeConstant.TUTORIAL)) {
            // 先转 TutorialExtraFieldsDTO, 筛选字段，再转成 map
            TutorialExtraFieldsDTO tutorialExtraFieldsDTO = BeanUtil.copyProperties(value, TutorialExtraFieldsDTO.class);
            extraFieldsMap = BeanUtil.beanToMap(tutorialExtraFieldsDTO, false, true);
        } else if (Objects.equals(businessTypeValue, BusinessTypeConstant.HOMEWORK)) {
            // 先转 HomeworkExtraFieldsDTO, 筛选字段，再转成 map
            HomeworkExtraFieldsDTO homeworkExtraFieldsDTO = BeanUtil.copyProperties(value, HomeworkExtraFieldsDTO.class);
            extraFieldsMap = BeanUtil.beanToMap(homeworkExtraFieldsDTO, false, true);
        } else {
            throw new TutorHeroesException("不支持的业务类型");
        }
        // 这里的 extraFieldsMap 是一个 map，key 是字段名，value 是字段值
        for (Map.Entry<String, Object> entry : extraFieldsMap.entrySet()) {
            PricePackageField pricePackageField = new PricePackageField();
            pricePackageField.setPricePackageId(pricePackageId);
            pricePackageField.setFieldCode(entry.getKey());
            pricePackageField.setFieldValue(entry.getValue().toString());
            pricePackageFields.add(pricePackageField);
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

    private List<ServiceGoodsVO> _mapServiceGoodsToVO(List<ServiceGoods> serviceGoods) {
        List<ServiceGoodsVO> serviceGoodsVOS = new ArrayList<>();
        List<Long> courseCategoryIds = serviceGoods.stream().map(ServiceGoods::getCourseCategoryId).collect(Collectors.toList());
        List<CourseCategoryVO> courseCategoryVOS = courseCategoryFeignClient.getCourseCategoriesByIds(courseCategoryIds).getData();
        Map<Long, CourseCategoryVO> CourseCategoryIdVOMap = courseCategoryVOS.stream().collect(Collectors.toMap(CourseCategoryVO::getId, e -> e));
        for (ServiceGoods serviceGood : serviceGoods) {
            ServiceGoodsVO serviceGoodsVO = _mapServiceGoodsToVO(serviceGood);
            serviceGoodsVO.setCourseCategory(CourseCategoryIdVOMap.get(serviceGood.getCourseCategoryId()));
            serviceGoodsVO.setStatus(ServiceGoodsStatusConstant.getNameByValue(serviceGood.getStatus()));
            serviceGoodsVOS.add(serviceGoodsVO);
        }
        return serviceGoodsVOS;
    }


    private List<ServiceGoodsBasicInfoVO> _mapServiceGoodsToServiceGoodsBasicInfoVO(List<ServiceGoods> serviceGoods, boolean includingCourseCategory, boolean includingTutor, boolean includingRate) {
        if (serviceGoods.isEmpty()) {
            return Collections.emptyList();
        }
        List<ServiceGoodsBasicInfoVO> serviceGoodsBasicInfoVOS = new ArrayList<>();

        // 获得 basic package 的报价
        List<Long> serviceGoodsIds = serviceGoods.stream().map(ServiceGoods::getId).collect(Collectors.toList());
        List<ServicePricePackage> basicPackages = servicePricePackageAccess.retrieveBasicPricePackagesByServiceGoodsIds(serviceGoodsIds);
        Map<Long, BigDecimal> basicPackagesMap = basicPackages.stream().collect(Collectors.toMap(ServicePricePackage::getServiceGoodsId, ServicePricePackage::getPrice));

        // // 获得 course category 的名称
        Map<Long, String> courseCategoryMap = new HashMap<>();
        if (includingCourseCategory) {
            List<Long> courseCategoryIds = serviceGoods.stream().map(ServiceGoods::getCourseCategoryId).collect(Collectors.toList());
            List<CourseCategoryVO> courseCategories = courseCategoryFeignClient.getCourseCategoriesByIds(courseCategoryIds).getData();
            courseCategoryMap = courseCategories.stream().collect(Collectors.toMap(CourseCategoryVO::getId, CourseCategoryVO::getChineseName));
        }

        // 获得 tutor basicInfo
        Map<Long, TutorBasicInfoVO> tutorBasicInfoMap = new HashMap<>();
        if (includingTutor) {
            List<Long> tutorIds = serviceGoods.stream().map(ServiceGoods::getTutorId).collect(Collectors.toList());
            ServerResponseEntity<List<TutorBasicInfoVO>> tutorBasicInfoResponse = tutorFeignClient.getTutorBasicInfosById(tutorIds);
            List<TutorBasicInfoVO> tutorBasicInfos = tutorBasicInfoResponse.getData();
            tutorBasicInfoMap = tutorBasicInfos.stream().collect(Collectors.toMap(e -> Long.parseLong(e.getId()), Function.identity()));
        }

        // 获得 rate
        Map<Long, ServiceRateStatistics> rateMap = new HashMap<>();
        if (includingRate) {
            List<ServiceRateStatistics> rates = serviceRateStatisticsAccess.retrieveServiceRateStatisticsByServiceGoodsIds(serviceGoodsIds);
            rateMap = rates.stream().collect(Collectors.toMap(ServiceRateStatistics::getId, Function.identity()));
        }

        for (ServiceGoods serviceGood : serviceGoods) {
            ServiceGoodsBasicInfoVO serviceGoodsBasicInfoVO = BeanUtil.copyProperties(serviceGood, ServiceGoodsBasicInfoVO.class);
            serviceGoodsBasicInfoVO.setImage(serviceGood.getImages().split(",")[0]);
            serviceGoodsBasicInfoVO.setPrice(basicPackagesMap.get(serviceGood.getId()).toString());
            serviceGoodsBasicInfoVO.setBusinessType(BusinessTypeConstant.getNameByValue(serviceGood.getBusinessType()));
            if (includingCourseCategory) {
                serviceGoodsBasicInfoVO.setCourseCategoryChineseName(courseCategoryMap.get(serviceGood.getCourseCategoryId()));
            }
            if (includingTutor) {
                serviceGoodsBasicInfoVO.setTutorBasicInfo(tutorBasicInfoMap.get(serviceGood.getTutorId()));
            }
            if (includingRate) {
                ServiceRateStatistics serviceRateStatistics = rateMap.get(serviceGood.getId());
                long totalRate = serviceRateStatistics.getFiveStarCount() * 5 + serviceRateStatistics.getFourStarCount() * 4
                        + serviceRateStatistics.getThreeStarCount() * 3 + serviceRateStatistics.getTwoStarCount() * 2
                        + serviceRateStatistics.getOneStarCount();
                serviceGoodsBasicInfoVO.setRateCount(serviceRateStatistics.getTotalRateCount());
                serviceGoodsBasicInfoVO.setAverageRate(String.format("%.1f", (float) totalRate / serviceRateStatistics.getTotalRateCount()));
            }
            serviceGoodsBasicInfoVOS.add(serviceGoodsBasicInfoVO);
        }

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
        log.info("pricePackageFieldsMap: {}", pricePackageFieldsMap);

        Map<String, ServicePricePackageVO> pricePackages = new HashMap<>();
        servicePricePackages.forEach(e -> {
            if (BusinessTypeConstant.APPLICATION.equals(businessType)) {
                ApplicationServicePricePackageVO applicationServicePricePackageVO = BeanUtil.mapToBean(pricePackageFieldsMap.get(e.getId()), ApplicationServicePricePackageVO.class, true, null);
                BeanUtil.copyProperties(e, applicationServicePricePackageVO);
                applicationServicePricePackageVO.setCountry(pricePackageFieldsMap.get(e.getId()).get("country").split(","));
                applicationServicePricePackageVO.setDegree(pricePackageFieldsMap.get(e.getId()).get("degree").split(","));
                pricePackages.put(PricePackageConstant.getNameByValue(e.getType()), applicationServicePricePackageVO);
            } else if (BusinessTypeConstant.TUTORIAL.equals(businessType)) {
                TutorialServicePricePackageVO tutorialServicePricePackageVO = BeanUtil.mapToBean(pricePackageFieldsMap.get(e.getId()), TutorialServicePricePackageVO.class, true, null);
                BeanUtil.copyProperties(e, tutorialServicePricePackageVO);
                pricePackages.put(PricePackageConstant.getNameByValue(e.getType()), tutorialServicePricePackageVO);
            } else if (BusinessTypeConstant.HOMEWORK.equals(businessType)) {
                HomeworkServicePricePackageVO homeworkServicePricePackageVO = BeanUtil.mapToBean(pricePackageFieldsMap.get(e.getId()), HomeworkServicePricePackageVO.class, true, null);
                BeanUtil.copyProperties(e, homeworkServicePricePackageVO);
                pricePackages.put(PricePackageConstant.getNameByValue(e.getType()), homeworkServicePricePackageVO);
            }
        });
        return pricePackages;
    }

    private Boolean _updatePricePackage(ServiceGoodsDTO serviceGoodsDTO) {
        boolean hasChanged = false;
        List<ServicePricePackage> storedServicePricePackages = servicePricePackageAccess.retrievePricePackagesByServiceGoodsId(serviceGoodsDTO.getId());
        Map<String, ServicePricePackageDTO> passedInPricePackages = serviceGoodsDTO.getPricePackage();
        List<ServicePricePackage> changedPricePackages = new ArrayList<>();
        List<ServicePricePackage> deletedPricePackages = new ArrayList<>();
        List<ServicePricePackage> newAddedPricePackages = new ArrayList<>();
        log.info("修改 price package 开始");
        if (storedServicePricePackages.size() == passedInPricePackages.size()) {
            log.info("修改 price package: 价格包数量相同");
            for (ServicePricePackage storedServicePricePackage : storedServicePricePackages) {
                String pricePackageType = PricePackageConstant.getNameByValue(storedServicePricePackage.getType());
                ServicePricePackageDTO passedInPricePackageDTO = passedInPricePackages.get(pricePackageType);
                ServicePricePackage passedInPricePackage = _mapDTOToServicePricePackage(passedInPricePackageDTO, pricePackageType, storedServicePricePackage.getServiceGoodsId());
                log.info("数据库里的 pricePackage: {}", storedServicePricePackage);
                log.info("前端传进来的 pricePackage: {}", passedInPricePackage);
                List<String> differentFields = CompareUtils.checkFieldsEqual(storedServicePricePackage, passedInPricePackage, servicePricePackageModifiableFields);
                if (differentFields.size() > 0) {
                    log.info("存在修改的字段: {}", differentFields);
                    changedPricePackages.add(passedInPricePackage);
                }
            }
        } else {
            log.info("修改 price package: 价格包数量不同");
            // 有可能也修改了 basic 的 package
            String pricePackageType = PricePackageConstant.getNameByValue(PricePackageConstant.BASIC);
            ServicePricePackageDTO passedInBasicPackageDTO = passedInPricePackages.get(pricePackageType);
            ServicePricePackage passedInBasicPackage = _mapDTOToServicePricePackage(passedInBasicPackageDTO, pricePackageType, serviceGoodsDTO.getId());
            ServicePricePackage storedBasicPackage = storedServicePricePackages.stream().filter(servicePricePackage -> Objects.equals(servicePricePackage.getType(), PricePackageConstant.BASIC)).collect(Collectors.toList()).get(0);
            if (CompareUtils.checkFieldsEqual(storedBasicPackage, passedInBasicPackage, servicePricePackageModifiableFields).size() > 0) {
                changedPricePackages.add(passedInBasicPackage);
            }
            if (storedServicePricePackages.size() > passedInPricePackages.size()) {
                List<ServicePricePackage> storedPackage = storedServicePricePackages.stream().filter(servicePricePackage -> !Objects.equals(servicePricePackage.getType(), PricePackageConstant.BASIC)).collect(Collectors.toList());
                deletedPricePackages.addAll(storedPackage);
            } else {
                ServicePricePackageDTO standardPackage = passedInPricePackages.get(PricePackageConstant.getNameByValue(PricePackageConstant.STANDARD));
                ServicePricePackage standard = BeanUtil.copyProperties(standardPackage, ServicePricePackage.class);
                standard.setServiceGoodsId(serviceGoodsDTO.getId());
                standard.setType(PricePackageConstant.STANDARD);
                newAddedPricePackages.add(standard);
                ServicePricePackageDTO premiumPackage = passedInPricePackages.get(PricePackageConstant.getNameByValue(PricePackageConstant.PREMIUM));
                ServicePricePackage premium = BeanUtil.copyProperties(premiumPackage, ServicePricePackage.class);
                premium.setServiceGoodsId(serviceGoodsDTO.getId());
                premium.setType(PricePackageConstant.PREMIUM);
                newAddedPricePackages.add(premium);
            }
        }

        // 修改 pricePackage
        for (ServicePricePackage changedPricePackage : changedPricePackages) {
            log.info("修改的 pricePackage: {}", changedPricePackage);
            hasChanged = true;
            servicePricePackageAccess.updateById(changedPricePackage, servicePricePackageModifiableFields);
        }
        // 删除 pricePackage
        if (!deletedPricePackages.isEmpty()) {
            log.info("删除的 pricePackage: {}", deletedPricePackages);
            hasChanged = true;
            servicePricePackageAccess.deleteBatchByIds(deletedPricePackages.stream().map(ServicePricePackage::getId).collect(Collectors.toList()));
        }
        // 新增 pricePackage
        for (ServicePricePackage newAddedPricePackage : newAddedPricePackages) {
            log.info("新增的 pricePackage: {}", newAddedPricePackage);
            hasChanged = true;
            servicePricePackageAccess.insert(newAddedPricePackage);
        }
        log.info("修改 price package 结束");
        // 修改 pricePackage 的 extra fields
        Boolean extraFieldsChanged = _updatePricePackageExtraFields(serviceGoodsDTO, deletedPricePackages, newAddedPricePackages);
        return hasChanged || extraFieldsChanged;
    }

    private Boolean _updatePricePackageExtraFields(ServiceGoodsDTO serviceGoodsDTO, List<ServicePricePackage> deletedPricePackages, List<ServicePricePackage> newAddedPricePackages) {
        boolean hasChanged = false;
        log.info("修改 price package 的 extra fields 开始");
        if (!deletedPricePackages.isEmpty()) {
            log.info("有 pricePackage 被删除, 所以删除对应的 extra fields");
            pricePackageFieldAccess.deleteBatchByPricePackageIds(deletedPricePackages.stream().map(ServicePricePackage::getId).collect(Collectors.toList()));
            hasChanged = true;
        }

        Integer businessType = BusinessTypeConstant.getValueByName(serviceGoodsDTO.getBusinessType());

        // 修改 pricePackage 的 extra fields
        List<Long> pricePackageIds = new ArrayList<>();
        serviceGoodsDTO.getPricePackage().forEach((k, v) -> pricePackageIds.add(v.getId()));

        List<PricePackageField> storedChangedPricePackageFields = pricePackageFieldAccess.retrievePricePackageFieldsByPricePackageIds(pricePackageIds);
        Map<Long, Map<String, String>> storedChangedPricePackageFieldsMap = storedChangedPricePackageFields.stream().collect(Collectors.groupingBy(PricePackageField::getPricePackageId, Collectors.toMap(PricePackageField::getFieldCode, PricePackageField::getFieldValue)));
        List<PricePackageField> changedPricePackageFields = new ArrayList<>();
        serviceGoodsDTO.getPricePackage().forEach((k, v) -> {
            // 这一段只处理修改的逻辑，新增的逻辑不处理
            if (v.getId() != null) {
                Map<String, String> storedPackageExtraFields = storedChangedPricePackageFieldsMap.get(v.getId());
                ServicePricePackageDTO storedPricePackageDTO = BeanUtil.mapToBean(storedPackageExtraFields, ServicePricePackageDTO.class, true, null);
                List<String> differentFields = new ArrayList<>();
                log.info("数据库里的 pricePackage 的 extra fields: {}", storedPricePackageDTO);
                log.info("前端传进来的 extra fields: {}", v);
                if (Objects.equals(BusinessTypeConstant.getValueByName(serviceGoodsDTO.getBusinessType()), (BusinessTypeConstant.APPLICATION))) {
                    differentFields = CompareUtils.checkFieldsEqual(storedPricePackageDTO, v, applicationServicePriceExtraFields);
                } else if (Objects.equals(BusinessTypeConstant.getValueByName(serviceGoodsDTO.getBusinessType()), (BusinessTypeConstant.TUTORIAL))) {
                    differentFields = CompareUtils.checkFieldsEqual(storedPricePackageDTO, v, tutorialServicePriceExtraFields);
                } else if (Objects.equals(BusinessTypeConstant.getValueByName(serviceGoodsDTO.getBusinessType()), (BusinessTypeConstant.HOMEWORK))) {
                    differentFields = CompareUtils.checkFieldsEqual(storedPricePackageDTO, v, homeworkServicePriceExtraFields);
                }
                if (differentFields.size() > 0) {
                    changedPricePackageFields.addAll(differentFields.stream().map(e -> {
                        PricePackageField pricePackageField = new PricePackageField();
                        pricePackageField.setPricePackageId(v.getId());
                        pricePackageField.setFieldCode(e);
                        Object property = BeanUtil.getProperty(v, e);
                        if (property instanceof String[]) {
                            pricePackageField.setFieldValue(String.join(",", (String[]) property));
                        } else {
                            pricePackageField.setFieldValue(property.toString());
                        }
                        return pricePackageField;
                    }).collect(Collectors.toList()));
                }
            }
        });
        if (!changedPricePackageFields.isEmpty()) {
            log.info("需要修改的 pricePackage 的 extra fields: {}", changedPricePackageFields);
            changedPricePackageFields.forEach(pricePackageField -> pricePackageFieldAccess.updateFieldByPricePackageIdAndFieldCode(pricePackageField));
            hasChanged = true;
        }

        if (!newAddedPricePackages.isEmpty()) {
            // 新增 pricePackage 的 extra fields
            List<PricePackageField> newPricePackageFields = new ArrayList<>();
            for (ServicePricePackage newAddedPricePackage : newAddedPricePackages) {
                ServicePricePackageDTO servicePricePackageDTO = serviceGoodsDTO.getPricePackage().get(PricePackageConstant.getNameByValue(newAddedPricePackage.getType()));
                List<PricePackageField> pricePackageFieldList = _mapServicePricePackageDTOToPricePackageFields(servicePricePackageDTO, businessType, newAddedPricePackage.getId());
                newPricePackageFields.addAll(pricePackageFieldList);
            }
            log.info("需要新增的 pricePackage 的 extra fields: {}", newPricePackageFields);
            pricePackageFieldAccess.insertBatch(newPricePackageFields);
            hasChanged = true;
        }
        log.info("修改 price package 的 extra fields 结束");
        return hasChanged;
    }

    private ServiceRateVO _mapServiceStatisticsToVO(ServiceRateStatistics serviceRateStatistics) {
        ServiceRateVO serviceRateVO = new ServiceRateVO();
        Long totalRateCount = serviceRateStatistics.getTotalRateCount();
        serviceRateVO.setTotalRateCount(totalRateCount);


        List<String> breakdownRateList = new ArrayList<>();
        breakdownRateList.add(String.format("%.1f", (float) serviceRateStatistics.getBreakdown1Total() / totalRateCount));
        breakdownRateList.add(String.format("%.1f", (float)serviceRateStatistics.getBreakdown2Total() / totalRateCount));
        breakdownRateList.add(String.format("%.1f", (float)serviceRateStatistics.getBreakdown3Total() / totalRateCount));
        serviceRateVO.setBreakdownRateList(breakdownRateList);

        List<Long> rateCountList = new ArrayList<>();
        // 顺序很重要
        rateCountList.add(serviceRateStatistics.getFiveStarCount());
        rateCountList.add(serviceRateStatistics.getFourStarCount());
        rateCountList.add(serviceRateStatistics.getThreeStarCount());
        rateCountList.add(serviceRateStatistics.getTwoStarCount());
        rateCountList.add(serviceRateStatistics.getOneStarCount());
        serviceRateVO.setRateCountList(rateCountList);

        long totalRate = serviceRateStatistics.getFiveStarCount() * 5 + serviceRateStatistics.getFourStarCount() * 4
                + serviceRateStatistics.getThreeStarCount() * 3 + serviceRateStatistics.getTwoStarCount() * 2
                + serviceRateStatistics.getOneStarCount();
        serviceRateVO.setTotalRateScore(totalRate);
        serviceRateVO.setAverageRate(String.format("%.1f", (float) totalRate / serviceRateStatistics.getTotalRateCount()));
        return serviceRateVO;
    }

    private List<ServiceRateVO> _mapServiceStatisticsToVO(List<ServiceRateStatistics> serviceRateStatistics) {
        List<ServiceRateVO> serviceRateVOList = new ArrayList<>();
        for (ServiceRateStatistics serviceRateStatistic : serviceRateStatistics) {
            serviceRateVOList.add(_mapServiceStatisticsToVO(serviceRateStatistic));
        }
        return serviceRateVOList;
    }

    @Transactional
    public void autoGenerateService(Long tutorId, List<ServiceGoodsAutoGenerationDTO> serviceGoodsAutoGenerationDTOList) {

        List<Long> courseCategoryIds = serviceGoodsAutoGenerationDTOList.stream().map(ServiceGoodsAutoGenerationDTO::getCourseCategoryId).collect(Collectors.toList());
        List<CourseCategoryVO> courseCategoryVOList = courseCategoryFeignClient.getCourseCategoriesByIds(courseCategoryIds).getData();
        Map<Long, String> courseCategoryIdChineseMap = courseCategoryVOList.stream().collect(Collectors.toMap(CourseCategoryVO::getId, CourseCategoryVO::getChineseName));

        List<TutorEducationVO> tutorEducationVOList = tutorFeignClient.getTutorEducations(tutorId).getData();
        StringBuilder educationInfo = new StringBuilder("我"); // 我
        for (TutorEducationVO tutorEducationVO : tutorEducationVOList) {
            educationInfo
                    .append(tutorEducationVO.getDegree()); // 本科
            if (Long.parseLong(tutorEducationVO.getEndTime()) < TimeUtils.now()) {
                educationInfo.append("毕业于"); // 毕业于
            } else {
                educationInfo.append("目前就读于"); // 就读于
            }
            educationInfo.append(tutorEducationVO.getUniversityBasicInfo().getChineseName()) // 曼彻斯特大学
                    .append(tutorEducationVO.getMajor()).append("专业"); // 计算机专业
        }
        educationInfo.append("，学历信息真实性可以看官方认证。");

        List<ServiceGoods> toSave = new ArrayList<>();

        for (ServiceGoodsAutoGenerationDTO serviceGoodsAutoGenerationDTO : serviceGoodsAutoGenerationDTOList) {
            Integer businessType = serviceGoodsAutoGenerationDTO.getBusinessType();
            Long courseCategoryId = serviceGoodsAutoGenerationDTO.getCourseCategoryId();
            String description;
            if (businessType.equals(BusinessTypeConstant.APPLICATION)) {
                description = StrUtil.format(DefaultServiceGoodsConstant.APPLICATION_TEMPLATE, educationInfo);
            } else if (businessType.equals(BusinessTypeConstant.TUTORIAL)) {
                description = StrUtil.format(DefaultServiceGoodsConstant.TUTORIAL_TEMPLATE, educationInfo);
            } else if (businessType.equals(BusinessTypeConstant.HOMEWORK)) {
                description = StrUtil.format(DefaultServiceGoodsConstant.HOMEWORK_TEMPLATE, educationInfo);
            } else {
                throw new TutorHeroesException("不支持的业务类型");
            }
            ServiceGoods serviceGoods = ServiceGoods.builder()
                    .tutorId(tutorId)
                    .title(StrUtil.format("我擅长{}相关方向的{}", courseCategoryIdChineseMap.get(courseCategoryId), BusinessTypeConstant.getNameByValue(businessType)))
                    .description(description)
                    .courseCategoryId(courseCategoryId)
                    .images(serviceGoodsAutoGenerationDTO.getImagePath())
                    .video("")
                    .searchTags(courseCategoryIdChineseMap.get(courseCategoryId))
                    .businessType(businessType)
                    .status(ServiceGoodsStatusConstant.ON_SALE).build();
            toSave.add(serviceGoods);
        }

        serviceGoodsAccess.batchInsert(toSave);

        List<ServicePricePackage> servicePricePackageList = new ArrayList<>();
        List<PricePackageField> pricePackageFields = new ArrayList<>();
        List<ServiceRateStatistics> serviceRateStatisticsList = new ArrayList<>();
        for (ServiceGoods serviceGoods : toSave) {
            // 2. 新建 price package
            Integer businessType = serviceGoods.getBusinessType();
            ServicePricePackage.ServicePricePackageBuilder builder = ServicePricePackage.builder()
                    .serviceGoodsId(serviceGoods.getId())
                    .detail("基础套餐，尝个鲜吧！")
                    .deliveryTime(PricePackageConstant.DEFAULT_DELIVERY_TIME)
                    .type(PricePackageConstant.BASIC);
            if (serviceGoods.getBusinessType().equals(BusinessTypeConstant.APPLICATION)) {
                builder.price(PricePackageConstant.APPLICATION_DEFAULT_PRICE);
            } else if (serviceGoods.getBusinessType().equals(BusinessTypeConstant.TUTORIAL)) {
                builder.price(PricePackageConstant.TUTORIAL_DEFAULT_PRICE);
            } else if (serviceGoods.getBusinessType().equals(BusinessTypeConstant.HOMEWORK)) {
                builder.price(PricePackageConstant.HOMEWORK_DEFAULT_PRICE);
            }
            servicePricePackageList.add(builder.build());

            ServiceRateStatistics serviceRateStatistics = ServiceRateStatistics.builder()
                    .totalRateCount(0L)
                    .oneStarCount(0L)
                    .twoStarCount(0L)
                    .threeStarCount(0L)
                    .fourStarCount(0L)
                    .fiveStarCount(0L)
                    .breakdown1Total(0L)
                    .breakdown2Total(0L)
                    .breakdown3Total(0L)
                    .tutorId(AuthUserContext.get().getId())
                    .businessType(businessType)
                    .build();
            serviceRateStatistics.setId(serviceGoods.getId());
            serviceRateStatisticsList.add(serviceRateStatistics);
        }
        servicePricePackageAccess.batchInsert(servicePricePackageList);
        serviceRateStatisticsAccess.batchCreateNew(serviceRateStatisticsList);

        for (int i = 0; i < toSave.size(); i++) {
            Integer businessType = toSave.get(i).getBusinessType();
            Map<String, Object> extraFieldsMap = new HashMap<>();
            if (BusinessTypeConstant.APPLICATION.equals(businessType)) {
                extraFieldsMap.put("personalStatementCount", "1");
                extraFieldsMap.put("includingDraft", true);
                extraFieldsMap.put("revisionTimes", "3");
                extraFieldsMap.put("country", "英国,澳洲");
                extraFieldsMap.put("degree", "本科,硕士");
            } else if (BusinessTypeConstant.TUTORIAL.equals(businessType)) {
                extraFieldsMap.put("lessonCount", "5");
                extraFieldsMap.put("includingPlayback", true);
                extraFieldsMap.put("isFreeAnswer", true);
                extraFieldsMap.put("isCustomize", true);
                extraFieldsMap.put("isExplainQuestion", true);
            } else if (BusinessTypeConstant.HOMEWORK.equals(businessType)) {
                extraFieldsMap.put("homeworkCount", "1");
                extraFieldsMap.put("includingOriginal", true);
                extraFieldsMap.put("includingTutorial", true);
                extraFieldsMap.put("revisionTimes", "3");
            } else {
                throw new TutorHeroesException("不支持的业务类型");
            }
            // 这里的 extraFieldsMap 是一个 map，key 是字段名，value 是字段值
            for (Map.Entry<String, Object> entry : extraFieldsMap.entrySet()) {
                PricePackageField pricePackageField = new PricePackageField();
                pricePackageField.setPricePackageId(servicePricePackageList.get(i).getId());
                pricePackageField.setFieldCode(entry.getKey());
                pricePackageField.setFieldValue(entry.getValue().toString());
                pricePackageFields.add(pricePackageField);
            }
        }

        pricePackageFieldAccess.insertBatch(pricePackageFields);
    }
}
