package com.seahigh.tutorheroes.backstage.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.backstage.access.mapper.DepartmentMapper;
import com.seahigh.tutorheroes.backstage.model.Department;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@Repository
public class DepartmentAccess {
    @Resource
    private DepartmentMapper departmentMapper;

    public Department createDepartment(Department department) {
        departmentMapper.insert(department);
        return department;
    }

    public List<Department> retrieveAll() {
        return departmentMapper.selectList(new QueryWrapper<>());
    }

    public Boolean updateDepartment(Department department) {
        Department toUpdate = new Department();
        toUpdate.setName(department.getName());
        toUpdate.setDescription(department.getDescription());
        toUpdate.setManagerId(department.getManagerId());
        toUpdate.setStatus(department.getStatus());
        toUpdate.setParentId(department.getParentId());
        toUpdate.setId(department.getId());
        return departmentMapper.updateById(toUpdate) > 0;
    }

    public boolean deleteDepartment(Long id) {
        Department department = new Department();
        department.setId(id);
        department.setTimeDeleted(TimeUtils.now());
        return departmentMapper.updateById(department) > 0;
    }
}
