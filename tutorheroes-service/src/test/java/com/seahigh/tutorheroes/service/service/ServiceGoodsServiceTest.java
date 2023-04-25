package com.seahigh.tutorheroes.service.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.remote.user.VO.TutorBasicInfoVO;
import com.seahigh.tutorheroes.remote.user.feign.TutorFeignClient;
import com.seahigh.tutorheroes.service.DTO.ApplicationExtraFieldsDTO;
import com.seahigh.tutorheroes.service.DTO.ServiceGoodsDTO;
import com.seahigh.tutorheroes.service.DTO.ServicePricePackageDTO;
import com.seahigh.tutorheroes.service.VO.ApplicationServicePricePackageVO;
import com.seahigh.tutorheroes.service.VO.ServiceGoodsVO;
import com.seahigh.tutorheroes.service.VO.ServicePricePackageVO;
import com.seahigh.tutorheroes.service.constant.BusinessTypeConstant;
import com.seahigh.tutorheroes.service.constant.PricePackageTypeConstant;
import com.seahigh.tutorheroes.service.model.ServiceGoods;
import com.seahigh.tutorheroes.service.model.ServicePricePackage;
import io.netty.util.internal.ThreadLocalRandom;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import javax.annotation.Resource;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * @author wangyonggang
 * @date 2023/4/20
 * @description
 */
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ServiceGoodsServiceTest {

    @MockBean
    private UniversityFeignClient universityFeignClient;

    @MockBean
    private TutorFeignClient tutorFeignClient;

    @Resource
    private ServiceGoodsService serviceGoodsService;

    private static Long serviceGoodsId;

    private static List<String> randomCountries;

    private static List<String> randomDegrees;

    public static final String SERVICE_GOODS_TITLE = "test title";

    public static final String[] SEARCH_TAGS = {"test1", "test2", "test3"};

    private static final Long COURSE_CATEGORY_ID = 25L; // Java

    private static final Long TUTOR_ID = 1644496269906939904L;

    private static final BigDecimal BASIC_PRICE = BigDecimal.valueOf(1000.00);

    private static final String[] PRICE_PACKAGE_TYPE = {"basic", "standard", "premium"};

    private static final List<String> COUNTRY = Arrays.asList("美国", "英国", "中国");

    private static final List<String> DEGREE = Arrays.asList("本科", "硕士", "博士");

    private static final String DESCRIPTION = "Test Description";

    private static final String[] IMAGES = {"http://test1", "http://test2"};

    @Test
    @Order(0)
    void saveNewServiceGoods() {
        ServiceGoodsDTO serviceGoodsDTO = new ServiceGoodsDTO();
        serviceGoodsDTO.setTitle(SERVICE_GOODS_TITLE);
        serviceGoodsDTO.setCourseCategoryId(COURSE_CATEGORY_ID);
        serviceGoodsDTO.setSearchTags(SEARCH_TAGS);
        serviceGoodsDTO.setBusinessType(BusinessTypeConstant.getNameByValue(BusinessTypeConstant.APPLICATION));

        Map<String, ServicePricePackageDTO> pricePackageDTOMap = new HashMap<>();
        for (int i = 1; i < 4; i++) {
            ServicePricePackage pricePackage = new ServicePricePackage(null, PRICE_PACKAGE_TYPE[i-1], PRICE_PACKAGE_TYPE[i-1] +" detail", i, BASIC_PRICE.multiply(BigDecimal.valueOf(i)), PricePackageTypeConstant.getValueByName(PRICE_PACKAGE_TYPE[i-1]));
            ServicePricePackageDTO basicPackageDTO = BeanUtil.copyProperties(pricePackage, ServicePricePackageDTO.class);
            Random random = ThreadLocalRandom.current();
            randomCountries = random.ints(0, COUNTRY.size()).distinct().limit(3).mapToObj(COUNTRY::get).collect(Collectors.toList());
            randomDegrees = random.ints(0, DEGREE.size()).distinct().limit(3).mapToObj(DEGREE::get).collect(Collectors.toList());
            ApplicationExtraFieldsDTO applicationExtraFieldsDTO = new ApplicationExtraFieldsDTO(i, i, i, i, false, 2 * i, randomCountries, randomDegrees);
            BeanUtil.copyProperties(applicationExtraFieldsDTO, basicPackageDTO);

            pricePackageDTOMap.put(PRICE_PACKAGE_TYPE[i-1], basicPackageDTO);
        }
        serviceGoodsDTO.setPricePackage(pricePackageDTOMap);

        serviceGoodsDTO.setDescription(DESCRIPTION);
        serviceGoodsDTO.setImages(IMAGES);

        serviceGoodsDTO.setTutorId(TUTOR_ID);
        serviceGoodsId = Long.valueOf(serviceGoodsService.saveNewServiceGoods(serviceGoodsDTO).getData());
        assertNotNull(serviceGoodsId);
        System.out.println(serviceGoodsId);
    }

    @Test
    @Order(1)
    void getServiceGoods() {
        CourseCategoryVO courseCategoryVO = new CourseCategoryVO();
        courseCategoryVO.setId(COURSE_CATEGORY_ID);
        when(universityFeignClient.getCourseCategoryById(COURSE_CATEGORY_ID)).thenReturn(ServerResponseEntity.success(courseCategoryVO));
        TutorBasicInfoVO tutorBasicInfoVO = new TutorBasicInfoVO();
        tutorBasicInfoVO.setId(TUTOR_ID.toString());
        when(tutorFeignClient.getTutorBasicInfo(TUTOR_ID)).thenReturn(ServerResponseEntity.success(tutorBasicInfoVO));

        ServerResponseEntity<ServiceGoodsVO> serviceGoodsResponse = serviceGoodsService.getServiceGoods(serviceGoodsId);
        assertTrue(serviceGoodsResponse.isSuccess());
        ServiceGoodsVO serviceGoodsVO = serviceGoodsResponse.getData();

//        TutorBasicInfoVO tutorBasicInfo = serviceGoodsVO.getTutorBasicInfo();
//        assertEquals(tutorBasicInfo.getId(), TUTOR_ID.toString());

        assertEquals(SERVICE_GOODS_TITLE, serviceGoodsVO.getTitle());
        assertEquals(COURSE_CATEGORY_ID, serviceGoodsVO.getCourseCategory().getId());
        assertEquals(Arrays.asList(SEARCH_TAGS), serviceGoodsVO.getSearchTags());
        assertEquals(BusinessTypeConstant.APPLICATION, BusinessTypeConstant.getValueByName(serviceGoodsVO.getBusinessType()));
        assertEquals(DESCRIPTION, serviceGoodsVO.getDescription());
        assertEquals(Arrays.asList(IMAGES), serviceGoodsVO.getImages());

        Map<String, ServicePricePackageVO> pricePackages = serviceGoodsVO.getPricePackages();
        assertEquals(3, pricePackages.size());
        for (int i = 1; i < 4; i++) {
            ApplicationServicePricePackageVO servicePricePackageVO = (ApplicationServicePricePackageVO) pricePackages.get(PRICE_PACKAGE_TYPE[i - 1]);
            assertEquals(PRICE_PACKAGE_TYPE[i - 1], servicePricePackageVO.getName());
            assertEquals(PRICE_PACKAGE_TYPE[i - 1] + " detail", servicePricePackageVO.getDetail());
            assertEquals(BASIC_PRICE.multiply(BigDecimal.valueOf(i)), BigDecimal.valueOf(Double.parseDouble(servicePricePackageVO.getPrice())));
            assertEquals(PricePackageTypeConstant.getValueByName(PRICE_PACKAGE_TYPE[i - 1]), servicePricePackageVO.getType());

            for (String s : servicePricePackageVO.getCountry()) {
                assertTrue(randomCountries.contains(s));
            }
            for (String s : servicePricePackageVO.getDegree()) {
                assertTrue(randomDegrees.contains(s));
            }

            assertEquals(i, servicePricePackageVO.getPersonalStatementCount());
            assertEquals(i, servicePricePackageVO.getRecommendLetterCount());
            assertEquals(i, servicePricePackageVO.getResumeCount());
            assertEquals(i, servicePricePackageVO.getResearchProposalCount());
            assertEquals(false, servicePricePackageVO.getIncludingDraft());
            assertEquals(2 * i, servicePricePackageVO.getRevisionTimes());
        }
    }

    @Test
    void updateServiceGoods() {

    }
}