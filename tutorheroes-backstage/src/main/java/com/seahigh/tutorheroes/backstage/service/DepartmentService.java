package com.seahigh.tutorheroes.backstage.service;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.backstage.VO.DepartmentTreeVO;
import com.seahigh.tutorheroes.backstage.access.DepartmentAccess;
import com.seahigh.tutorheroes.backstage.model.Department;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author wangyonggang
 * @date 2023/5/25
 * @description
 */
@Service
public class DepartmentService {
    @Resource
    private DepartmentAccess departmentAccess;

    public ServerResponseEntity<Department> createDepartment(Department department) {
        return ServerResponseEntity.success(departmentAccess.createDepartment(department));
    }

    public ServerResponseEntity<DepartmentTreeVO> getDepartmentTree() {
        List<Department> departments = departmentAccess.retrieveAll();
        // TODO 获取部门负责人的名字

        // 讲 department 打成 tree 结构
        List<DepartmentTreeVO> departmentTreeVOS = BeanUtil.copyToList(departments, DepartmentTreeVO.class);
        Map<Long, List<DepartmentTreeVO>> parentIdDeparmentMap = departmentTreeVOS.stream().collect(Collectors.groupingBy(DepartmentTreeVO::getParentId, Collectors.toList()));
        // 根部门的 parentId 是 0L
        DepartmentTreeVO root = parentIdDeparmentMap.get(0L).get(0);
        List<DepartmentTreeVO> children = parentIdDeparmentMap.get(root.getId());
        while (children.size() > 0) {
            DepartmentTreeVO remove = children.remove(0);
            List<DepartmentTreeVO> removeChildren = parentIdDeparmentMap.get(remove.getId());
            if (removeChildren.size() > 0) {
                remove.setChildren(removeChildren);
                children.addAll(removeChildren);
            }
        }
        return ServerResponseEntity.success(root);
    }

    public ServerResponseEntity<String> updateDepartment(Department department) {
        if (departmentAccess.updateDepartment(department)) {
            return ServerResponseEntity.success("success");
        } else {
            return ServerResponseEntity.showFailMsg("更新失败");
        }
    }

    public ServerResponseEntity<String> deleteDepartment(Long id) {
        if (departmentAccess.deleteDepartment(id)) {
            return ServerResponseEntity.success("success");
        } else {
            return ServerResponseEntity.showFailMsg("删除失败");
        }
    }
}
