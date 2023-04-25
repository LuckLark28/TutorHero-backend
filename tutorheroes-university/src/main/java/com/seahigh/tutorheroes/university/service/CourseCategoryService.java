package com.seahigh.tutorheroes.university.service;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.university.access.CourseCategoryAccess;
import com.seahigh.tutorheroes.university.model.CourseCategory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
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


    public ServerResponseEntity<List<CourseCategoryVO>> getAllCourseCategoriesInTree() {
        List<CourseCategory> courseCategories = courseCategoryAccess.retrieveAllCategory();

        HashMap<Long, CourseCategoryVO> courseCategoryHashMap = new HashMap<>();

        courseCategories.forEach(courseCategory -> {
           courseCategoryHashMap.put(courseCategory.getId(), BeanUtil.copyProperties(courseCategory, CourseCategoryVO.class));
        });

        courseCategoryHashMap.forEach((k, v) -> {
            if (v.getParentId() != 0) {
                CourseCategoryVO parent = courseCategoryHashMap.get(v.getParentId());
                parent.getChildren().add(v);
            }
        });
        List<CourseCategoryVO> res = courseCategoryHashMap.values().stream().filter(v -> v.getParentId() == 0).collect(Collectors.toList());
        return ServerResponseEntity.success(res);
    }

    public ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByParentId(Long parentId) {
        List<CourseCategory> data = courseCategoryAccess.retrieveCourseCategoryByParentId(parentId);
        return ServerResponseEntity.success(BeanUtil.copyToList(data, CourseCategoryVO.class));
    }

    public ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByIds(List<Long> ids) {
        List<CourseCategory> courseCategories = courseCategoryAccess.retrieveCourseCategoryByIds(ids);
        return ServerResponseEntity.success(BeanUtil.copyToList(courseCategories, CourseCategoryVO.class));
    }

    public ServerResponseEntity<List<String>> getCourseCategoryChineseNamesByIds(List<Long> ids) {
        List<CourseCategory> courseCategories = courseCategoryAccess.retrieveCourseCategoryByIds(ids);
        List<String> res = courseCategories.stream().map(CourseCategory::getChineseName).collect(Collectors.toList());
        return ServerResponseEntity.success(res);
    }

    public ServerResponseEntity<CourseCategoryVO> getCourseCategoryById(Long id) {
        CourseCategory courseCategory = courseCategoryAccess.retrieveCourseCategoryById(id);
        CourseCategoryVO courseCategoryVO = BeanUtil.copyProperties(courseCategory, CourseCategoryVO.class);
        _recursivelyGetParent(courseCategoryVO);
        return ServerResponseEntity.success(courseCategoryVO);
    }

    public ServerResponseEntity<List<CourseCategoryVO>> getCourseCategoriesByLevel(Integer level) {
        List<CourseCategory> courseCategories = courseCategoryAccess.retrieveCourseCategoryByLevel(level);
        return ServerResponseEntity.success(BeanUtil.copyToList(courseCategories, CourseCategoryVO.class));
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
