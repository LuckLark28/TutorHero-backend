package com.seahigh.tutorheroes.university.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.utils.CompareUtils;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.security.AuthUserContext;
import com.seahigh.tutorheroes.university.DTO.OrderCaseDTO;
import com.seahigh.tutorheroes.university.DTO.OrderCaseQueryDTO;
import com.seahigh.tutorheroes.university.VO.OrderCaseVO;
import com.seahigh.tutorheroes.university.access.OrderCaseAccess;
import com.seahigh.tutorheroes.university.access.OrderCaseFileAccess;
import com.seahigh.tutorheroes.university.constant.OrderCaseStatusEnum;
import com.seahigh.tutorheroes.university.model.OrderCase;
import com.seahigh.tutorheroes.university.model.OrderCaseFile;
import com.seahigh.tutorheroes.university.util.OrderCaseBeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/7/20
 * @description
 */
@Service
@Slf4j
public class OrderCaseService {

    @Resource
    private OrderCaseAccess orderCaseAccess;
    @Resource
    private OrderCaseFileAccess orderCaseFileAccess;
    @Resource
    private UniversityService universityService;
    @Resource
    private CourseCategoryService courseCategoryService;

    @Transactional
    public void createNewOrderCase(OrderCaseDTO orderCaseDTO) {
        OrderCase orderCase = BeanUtil.copyProperties(orderCaseDTO, OrderCase.class);
        orderCaseAccess.insert(orderCase);
        List<OrderCaseFile> toSaveFiles = new ArrayList<>();
        for (String file : orderCaseDTO.getFiles()) {
            toSaveFiles.add(new OrderCaseFile(orderCase.getId(), file));
        }
        orderCaseFileAccess.batchInsert(toSaveFiles);
    }

    public PageVO<OrderCaseVO> getOrderCaseInPage(PageDTO pageDTO, OrderCaseQueryDTO orderCaseQueryDTO) {
        log.info("getOrderCaseInPage: {}, {}", pageDTO, orderCaseQueryDTO);
        Page<OrderCase> orderCasePage = orderCaseAccess.retrieveOrderCasePage(pageDTO, orderCaseQueryDTO);
        PageVO<OrderCaseVO> pageVO = new PageVO<>();
        pageVO.setTotal(orderCasePage.getTotal());
        pageVO.setCurrent(orderCasePage.getCurrent());

        List<OrderCase> records = orderCasePage.getRecords();
        pageVO.setList(_mapModelToOrderCaseVO(records));

        return pageVO;
    }

    public List<OrderCaseVO> getOrderCasesByTutorId(Long tutorId, Integer businessTypeValue) {
        List<OrderCase> orderCases = orderCaseAccess.retrieveOrderCaseList(tutorId, businessTypeValue);
        return _mapModelToOrderCaseVO(orderCases);
    }

    @Transactional
    public void updateOrderCase(OrderCaseDTO orderCaseDTO) {
        log.info("updateOrderCase: {}", orderCaseDTO);
        OrderCase savedOrderCase = orderCaseAccess.retrieveOrderCase(orderCaseDTO.getId());

        if (!Objects.equals(savedOrderCase.getTutorId(), AuthUserContext.get().getId()) && !AuthUserContext.get().getSysType().equals(SystemTypeEnum.PLATFORM.value())) {
            throw new RuntimeException("无权限修改");
        }

        OrderCase orderCase = BeanUtil.copyProperties(orderCaseDTO, OrderCase.class);
        List<String> toUpdateFields = CompareUtils.checkFieldsEqual(orderCase, savedOrderCase, "description", "universityId", "courseCategoryId", "lot");
        log.info("toUpdateFields: {}", toUpdateFields);
        if (toUpdateFields.size() > 0) {
            OrderCase toUpdate = new OrderCase();
            BeanUtil.setProperty(toUpdate, "id", orderCase.getId());
            for (String field : toUpdateFields) {
                BeanUtil.setProperty(toUpdate, field, BeanUtil.getProperty(orderCaseDTO, field));
            }
            toUpdate.setStatus(OrderCaseStatusEnum.WAIT_VERIFY.getValue());
            orderCaseAccess.updateById(orderCase);
        }

        List<String> files = orderCaseDTO.getFiles();
        List<OrderCaseFile> orderCaseFiles = orderCaseFileAccess.retrieveOrderCaseFiles(orderCase.getId());
        List<String> pathList = orderCaseFiles.stream().map(OrderCaseFile::getPath).collect(Collectors.toList());
        Collection<String> toRemove = CollectionUtil.subtract(pathList, files);
        Collection<String> toAdd = CollectionUtil.subtract(files, pathList);
        log.info("toAdd files: {}", toAdd);
        log.info("toRemove files: {}", toRemove);
        if (toRemove.size() > 0) {
            orderCaseFileAccess.deleteBatch(toRemove);
        }
        if (toAdd.size() > 0) {
            List<OrderCaseFile> toSaveFiles = new ArrayList<>();
            for (String file : toAdd) {
                toSaveFiles.add(new OrderCaseFile(orderCase.getId(), file));
            }
            orderCaseFileAccess.batchInsert(toSaveFiles);
        }
        if ((toRemove.size() > 0 | toAdd.size() > 0) && toUpdateFields.size() == 0) {
            OrderCase toUpdate = new OrderCase();
            BeanUtil.setProperty(toUpdate, "id", orderCase.getId());
            toUpdate.setStatus(OrderCaseStatusEnum.WAIT_VERIFY.getValue());
            orderCaseAccess.updateById(toUpdate);
        }
    }

    public void deleteOrderCase(Long id) {
        orderCaseAccess.deleteById(id);
    }

    public void verifyOrderCase(Long orderCaseId, Boolean pass) {
        OrderCase orderCase = new OrderCase();
        orderCase.setStatus(pass ? OrderCaseStatusEnum.VERIFIED.getValue() : OrderCaseStatusEnum.REJECTED.getValue());
        orderCase.setId(orderCaseId);
        orderCaseAccess.updateById(orderCase);
    }

    public void updateOrderCaseStatus(Long id, OrderCaseStatusEnum orderCaseStatusEnum) {
        OrderCase orderCase = new OrderCase();
        orderCase.setStatus(orderCaseStatusEnum.getValue());
        orderCase.setId(id);
        orderCaseAccess.updateById(orderCase);
    }

    private List<OrderCaseVO> _mapModelToOrderCaseVO(List<OrderCase> orderCases) {
        if (CollectionUtil.isEmpty(orderCases)) {
            return new ArrayList<>();
        }
        List<Long> orderCaseIds = orderCases.stream().map(OrderCase::getId).collect(Collectors.toList());
        List<OrderCaseFile> orderCaseFiles = orderCaseFileAccess.retrieveOrderCaseFiles(orderCaseIds);
        List<Long> universityIds = orderCases.stream().map(OrderCase::getUniversityId).collect(Collectors.toList());
        List<UniversityBasicInfoVO> universityBasicInfoList = universityService.getUniversityBasicInfoByIds(universityIds);
        List<Long> courseCategoryIds = orderCases.stream().map(OrderCase::getCourseCategoryId).collect(Collectors.toList());
        List<CourseCategoryVO> courseCategoryList = courseCategoryService.getCourseCategoriesByIds(courseCategoryIds);
        return OrderCaseBeanUtil.mapModelToOrderCaseVO(orderCases, orderCaseFiles, universityBasicInfoList, courseCategoryList);
    }
}
