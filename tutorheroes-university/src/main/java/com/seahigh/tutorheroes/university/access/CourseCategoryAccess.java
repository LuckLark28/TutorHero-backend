package com.seahigh.tutorheroes.university.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.exception.TutorHeroesException;
import com.seahigh.tutorheroes.university.access.mapper.CourseCategoryMapper;
import com.seahigh.tutorheroes.university.model.CourseCategory;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/4/12
 * @description
 */
@Repository
public class CourseCategoryAccess {

    @Resource
    private CourseCategoryMapper courseCategoryMapper;

    private final BaseQueryWrapperFactory<CourseCategory> queryFactory = new BaseQueryWrapperFactory<>();

    public int insert(CourseCategory courseCategory) {
        return courseCategoryMapper.insert(courseCategory);
    }

    public int deleteCourseCategoryById(Long id) {
        return courseCategoryMapper.deleteById(id);
    }

    public int updateCourseCategoryById(CourseCategory courseCategory) {
        if (courseCategory.getId() == null) {
            throw new TutorHeroesException("id 不能为空");
        }
        return courseCategoryMapper.updateById(courseCategory);
    }

    public CourseCategory retrieveCourseCategoryById(Long id) {
        return courseCategoryMapper.selectById(id);
    }

    public List<CourseCategory> retrieveCourseCategoryByIds(List<Long> ids) {
        QueryWrapper<CourseCategory> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("id", ids);
        return courseCategoryMapper.selectList(queryWrapper);
    }

    public List<CourseCategory> retrieveCourseCategoryByParentId(Long parentId) {
        QueryWrapper<CourseCategory> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("parent_id", parentId);
        return courseCategoryMapper.selectList(queryWrapper);
    }

    public List<CourseCategory> retrieveAllCategory() {
        QueryWrapper<CourseCategory> queryWrapper = queryFactory.getQueryWrapper();
        return courseCategoryMapper.selectList(queryWrapper);
    }

    public List<CourseCategory> retrieveCourseCategoryByLevel(Integer level) {
        QueryWrapper<CourseCategory> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.eq("level", level);
        return courseCategoryMapper.selectList(queryWrapper);
    }
}
