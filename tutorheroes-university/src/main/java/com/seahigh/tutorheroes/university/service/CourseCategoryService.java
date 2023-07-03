package com.seahigh.tutorheroes.university.service;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.university.access.CourseCategoryAccess;
import com.seahigh.tutorheroes.university.model.CourseCategory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author wangyonggang
 * @date 2023/4/12
 * @description
 */
@Service
public class CourseCategoryService {

    @Resource
    CourseCategoryAccess courseCategoryAccess;

    public List<CourseCategoryVO> getAllCourseCategoriesInTree() {
        List<CourseCategory> courseCategories = courseCategoryAccess.retrieveAllCategory();

        HashMap<Long, CourseCategoryVO> courseCategoryHashMap = new HashMap<>();

        for (CourseCategory courseCategory : courseCategories) {
            courseCategoryHashMap.put(courseCategory.getId(), BeanUtil.copyProperties(courseCategory, CourseCategoryVO.class));
        }

        for (Map.Entry<Long, CourseCategoryVO> entry : courseCategoryHashMap.entrySet()) {
            CourseCategoryVO courseCategoryVO = entry.getValue();
            if (courseCategoryVO.getParentId() != 0) {
                CourseCategoryVO parent = courseCategoryHashMap.get(courseCategoryVO.getParentId());
                parent.getChildren().add(courseCategoryVO);
            }
        }
        return courseCategoryHashMap.values().stream().filter(v -> v.getParentId() == 0).collect(Collectors.toList());
    }

    public List<CourseCategoryVO> getCourseCategoriesByParentId(Long parentId) {
        List<CourseCategory> data = courseCategoryAccess.retrieveCourseCategoryByParentId(parentId);
        return BeanUtil.copyToList(data, CourseCategoryVO.class);
    }

    public List<CourseCategoryVO> getCourseCategoriesByIds(List<Long> ids) {
        List<CourseCategory> courseCategories = courseCategoryAccess.retrieveCourseCategoryByIds(ids);
        return BeanUtil.copyToList(courseCategories, CourseCategoryVO.class);
    }

    public CourseCategoryVO getCourseCategoryById(Long id) {
        CourseCategory courseCategory = courseCategoryAccess.retrieveCourseCategoryById(id);
        CourseCategoryVO courseCategoryVO = BeanUtil.copyProperties(courseCategory, CourseCategoryVO.class);
        _recursivelyGetParent(courseCategoryVO);
        return courseCategoryVO;
    }

    public List<CourseCategoryVO> getCourseCategoriesByLevel(Integer level) {
        List<CourseCategory> courseCategories = courseCategoryAccess.retrieveCourseCategoryByLevel(level);
        return BeanUtil.copyToList(courseCategories, CourseCategoryVO.class);
    }

    private void _recursivelyGetParent(CourseCategoryVO courseCategoryVO) {
        Long parentId = courseCategoryVO.getParentId();
        if (parentId != 0) {
            CourseCategory parent = courseCategoryAccess.retrieveCourseCategoryById(parentId);
            CourseCategoryVO parentVO = BeanUtil.copyProperties(parent, CourseCategoryVO.class);
            courseCategoryVO.setParent(parentVO);
            _recursivelyGetParent(parentVO);
        }

    }

}
