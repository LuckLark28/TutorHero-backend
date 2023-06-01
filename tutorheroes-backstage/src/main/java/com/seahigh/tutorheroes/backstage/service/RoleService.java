package com.seahigh.tutorheroes.backstage.service;

import com.seahigh.tutorheroes.backstage.access.RoleAccess;
import com.seahigh.tutorheroes.backstage.model.Role;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@Service
public class RoleService {
    @Resource
    private RoleAccess roleAccess;

    public List<Role> getRolesByDepartmentId(Long departmentId) {
        return roleAccess.retrieveRolesByDepartmentId(departmentId);
    }

    public Role createNewRole(Role role) {
        return roleAccess.createNewRole(role);
    }

}
