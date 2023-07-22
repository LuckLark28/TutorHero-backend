package com.seahigh.tutorheroes.university.util;

import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.university.VO.OrderCaseVO;
import com.seahigh.tutorheroes.university.constant.OrderCaseStatusEnum;
import com.seahigh.tutorheroes.university.model.OrderCase;
import com.seahigh.tutorheroes.university.model.OrderCaseFile;

import java.rmi.MarshalledObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/7/21
 * @description
 */
public class OrderCaseBeanUtil {

    public static List<OrderCaseVO> _mapModelToOrderCaseVO(List<OrderCase> orderCaseList, List<OrderCaseFile> orderCaseFileList, List<UniversityBasicInfoVO> universityBasicInfoVOList, List<CourseCategoryVO> courseCategoryVOList) {
        List<OrderCaseVO> orderCaseVOList = new ArrayList<>();
        Map<Long, UniversityBasicInfoVO> universityBasicInfoVOMap = universityBasicInfoVOList.stream().collect(Collectors.toMap(UniversityBasicInfoVO::getId, Function.identity()));
        Map<Long, CourseCategoryVO> courseCategoryVOMap = courseCategoryVOList.stream().collect(Collectors.toMap(CourseCategoryVO::getId, Function.identity()));
        for (OrderCase record : orderCaseList) {
            OrderCaseVO orderCaseVO = new OrderCaseVO();
            orderCaseVO.setDescription(record.getDescription());
            orderCaseVO.setTutorId(record.getTutorId());
            orderCaseVO.setBusinessType(record.getBusinessType());
            orderCaseVO.setUniversityBasicInfo(universityBasicInfoVOMap.get(record.getUniversityId()));
            orderCaseVO.setCourseCategory(courseCategoryVOMap.get(record.getCourseCategoryId()));
            orderCaseVO.setLot(record.getLot());
            orderCaseVO.setStatus(OrderCaseStatusEnum.getByValue(record.getStatus()).getName());
            orderCaseVOList.add(orderCaseVO);
        }
        Map<Long, List<String>> orderCaseFileMap = orderCaseFileList.stream().collect(Collectors.groupingBy(OrderCaseFile::getOrderCaseId, Collectors.mapping(OrderCaseFile::getPath, Collectors.toList())));
        for (OrderCaseVO orderCaseVO : orderCaseVOList) {
            orderCaseVO.setFiles(orderCaseFileMap.get(Long.valueOf(orderCaseVO.getId())));
        }

        return orderCaseVOList;
    }

    public static List<OrderCaseVO> mapModelToOrderCaseVO(List<OrderCase> orderCaseList, List<OrderCaseFile> orderCaseFileList, List<UniversityBasicInfoVO> universityBasicInfoVOList, List<CourseCategoryVO> courseCategoryVOList) {
        List<OrderCaseVO> orderCaseVOList = new ArrayList<>();
        Map<Long, UniversityBasicInfoVO> universityBasicInfoVOMap = universityBasicInfoVOList.stream().collect(Collectors.toMap(UniversityBasicInfoVO::getId, Function.identity()));
        Map<Long, CourseCategoryVO> courseCategoryVOMap = courseCategoryVOList.stream().collect(Collectors.toMap(CourseCategoryVO::getId, Function.identity()));
        for (OrderCase record : orderCaseList) {
            OrderCaseVO orderCaseVO = cn.hutool.core.bean.BeanUtil.copyProperties(record, OrderCaseVO.class);
            orderCaseVO.setStatus(OrderCaseStatusEnum.getByValue(record.getStatus()).getName());
            orderCaseVO.setCourseCategory(courseCategoryVOMap.get(record.getCourseCategoryId()));
            orderCaseVO.setUniversityBasicInfo(universityBasicInfoVOMap.get(record.getUniversityId()));
            orderCaseVOList.add(orderCaseVO);
        }
        Map<Long, List<String>> orderCaseFileMap = orderCaseFileList.stream().collect(Collectors.groupingBy(OrderCaseFile::getOrderCaseId, Collectors.mapping(OrderCaseFile::getPath, Collectors.toList())));
        for (OrderCaseVO orderCaseVO : orderCaseVOList) {
            orderCaseVO.setFiles(orderCaseFileMap.get(Long.valueOf(orderCaseVO.getId())));
        }

        return orderCaseVOList;
    }
}
