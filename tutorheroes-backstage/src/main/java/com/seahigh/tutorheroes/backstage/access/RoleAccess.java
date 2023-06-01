package com.seahigh.tutorheroes.backstage.access;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.backstage.access.mapper.RoleMapper;
import com.seahigh.tutorheroes.backstage.model.Role;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@Repository
public class RoleAccess {

    @Resource
    private RoleMapper roleMapper;

    private final BaseQueryWrapperFactory<Role> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    public List<Role> retrieveRolesByDepartmentId(Long departmentId) {
        QueryWrapper<Role> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("department_id", departmentId);
        return roleMapper.selectList(queryWrapper);
    }

    public Role createNewRole(Role role) {
        roleMapper.insert(role);
        return role;
    }
}
