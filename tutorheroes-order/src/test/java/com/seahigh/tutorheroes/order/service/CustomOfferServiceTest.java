package com.seahigh.tutorheroes.order.service;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.CustomOfferDTO;
import com.seahigh.tutorheroes.order.DTO.CustomOfferExtraFieldsDTO;
import com.seahigh.tutorheroes.order.VO.CustomOfferVO;
import com.seahigh.tutorheroes.order.access.CustomOfferAccess;
import com.seahigh.tutorheroes.order.access.CustomOfferExtraFieldAccess;
import com.seahigh.tutorheroes.order.constant.CustomOfferStatus;
import com.seahigh.tutorheroes.order.model.CustomOffer;
import com.seahigh.tutorheroes.order.model.CustomOfferExtraField;
import com.seahigh.tutorheroes.remote.service.constant.BusinessTypeConstant;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
@SpringBootTest
//@ActiveProfiles("test")
//@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CustomOfferServiceTest {

    @Resource
    private CustomOfferService customOfferService;

    @MockBean
    private CustomOfferAccess customOfferAccess;

    @MockBean
    private CustomOfferExtraFieldAccess customOfferExtraFieldAccess;

    private static final Long SERVICE_GOODS_ID = 1L;
    private static final Long TARGET_USER_ID = 1L;
    private static final Long TIME_TO_DELIVER = System.currentTimeMillis() / 100;
    private static final BigDecimal PRICE = new BigDecimal("100.00");
    private static final String DESCRIPTION = "test description";

    private static final String[] APPLICATION_EXTRA_FIELDS = {"personalStatementCount", "recommendationLetterCount", "resumeCount", "researchProposalCount", "revisionTimes", "includingDraft", "degree", "country"};
    private static final String[] TUTORIAL_EXTRA_FIELDS = {"lessonCount", "includingPlayback", "isFreeAnswer", "isCustomize", "isExplainQuestion"};
    private static final String[] HOMEWORK_EXTRA_FIELDS = {"homeworkCount", "includingOriginal", "includingTutorial"};

    private static final CustomOffer customOffer = new CustomOffer();

    private static final List<CustomOfferExtraField> customOfferExtraFields = new ArrayList<>();

    @BeforeAll
    static void beforeAll() {
        customOffer.setServiceGoodsId(SERVICE_GOODS_ID);
        customOffer.setTargetUserId(TARGET_USER_ID);
        customOffer.setPrice(PRICE);
        customOffer.setTimeToDeliver(TIME_TO_DELIVER);
        customOffer.setDescription(DESCRIPTION);
        customOffer.setBusinessType(BusinessTypeConstant.APPLICATION);
        customOffer.setStatus(CustomOfferStatus.VALID);

        for (String applicationExtraField : APPLICATION_EXTRA_FIELDS) {
            CustomOfferExtraField customOfferExtraField = new CustomOfferExtraField();
            customOfferExtraField.setCustomOfferId(customOffer.getId());
            customOfferExtraField.setFieldKey(applicationExtraField);
            customOfferExtraField.setFieldValue(applicationExtraField + " value");
            customOfferExtraFields.add(customOfferExtraField);
        }
    }

    @BeforeEach
    void beforeEach() {
        when(customOfferAccess.createNew(any(CustomOffer.class))).thenReturn(customOffer);
        for (CustomOfferExtraField customOfferExtraField : customOfferExtraFields) {
            when(customOfferExtraFieldAccess.create(customOfferExtraField)).thenReturn(customOfferExtraField);
        }
    }

    @Test
    public void testCreate() {
        CustomOfferDTO customOfferDTO = new CustomOfferDTO(SERVICE_GOODS_ID, TARGET_USER_ID, TIME_TO_DELIVER, PRICE, DESCRIPTION, "留学申请", BeanUtil.copyToList(customOfferExtraFields, CustomOfferExtraFieldsDTO.class));
        ServerResponseEntity<CustomOfferVO> customOfferVOServerResponseEntity = customOfferService.create(customOfferDTO);
        assertTrue(customOfferVOServerResponseEntity.isSuccess());
        CustomOfferVO data = customOfferVOServerResponseEntity.getData();
        System.out.println(data.toString());
        assertEquals(SERVICE_GOODS_ID, Long.valueOf(data.getServiceGoodsId()));
        assertEquals(TARGET_USER_ID, Long.valueOf(data.getTargetUserId()));
        assertEquals(TIME_TO_DELIVER, data.getTimeToDeliver());
        assertEquals(data.getPrice().compareTo(String.valueOf(PRICE)), 0);
        assertEquals(DESCRIPTION, data.getDescription());
        assertEquals(BusinessTypeConstant.APPLICATION, BusinessTypeConstant.getValueByName(data.getBusinessType()));
        assertEquals(CustomOfferStatus.VALID, Integer.valueOf(data.getStatus()));
        assertEquals(APPLICATION_EXTRA_FIELDS.length, data.getExtraFields().size());
        data.getExtraFields().forEach((k, v) -> {
            assertEquals(v, k + " value");
        });

    }

}