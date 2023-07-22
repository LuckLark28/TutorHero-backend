package com.seahigh.tutorheroes.university.VO;

import com.seahigh.tutorheroes.common.vo.BaseVO;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/21
 * @description
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderCaseVO extends BaseVO {

        private String description;

        private Long tutorId;

        private Integer businessType;

        private UniversityBasicInfoVO universityBasicInfo;

        private CourseCategoryVO courseCategory;

        private String lot;

        private String status;

        private List<String> files;

}
