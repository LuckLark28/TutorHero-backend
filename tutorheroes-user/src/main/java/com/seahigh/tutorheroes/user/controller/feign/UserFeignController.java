package com.seahigh.tutorheroes.user.controller.feign;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.DTO.UserQueryDTO;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import com.seahigh.tutorheroes.remote.user.feign.UserFeignClient;
import com.seahigh.tutorheroes.user.model.user.User;
import com.seahigh.tutorheroes.user.service.UserService;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/20
 * @description
 */
@RestController
public class UserFeignController implements UserFeignClient {
    @Resource
    private UserService userService;

    @Override
    public ServerResponseEntity<UserPublicVO> getUserPublicInfoByUserId(Long userId) {
        User user = userService.getUserByUserId(userId);
        return ServerResponseEntity.success(BeanUtil.copyProperties(user, UserPublicVO.class));
    }

    @Override
    public ServerResponseEntity<List<UserPublicVO>> getUserPublicInfosByIds(List<Long> customerIds) {
        List<User> users = userService.getUserListByIds(customerIds);
        return ServerResponseEntity.success(BeanUtil.copyToList(users, UserPublicVO.class));
    }
}
