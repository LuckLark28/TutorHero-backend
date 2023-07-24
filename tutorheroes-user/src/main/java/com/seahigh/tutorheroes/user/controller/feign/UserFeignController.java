package com.seahigh.tutorheroes.user.controller.feign;

import cn.hutool.core.bean.BeanUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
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
    public UserPublicVO getUserPublicInfoByUserId(Long userId) {
        User user = userService.getUserByUserId(userId);
        return BeanUtil.copyProperties(user, UserPublicVO.class);
    }

    @Override
    public List<UserPublicVO> getUserPublicInfosByIds(List<Long> userIds) {
        List<User> users = userService.getUserListByIds(userIds);
        return BeanUtil.copyToList(users, UserPublicVO.class);
    }

    @Override
    public List<UserDetailVO> getUserDetailInfosByIds(List<Long> userIds) {
        List<User> users = userService.getUserListByIds(userIds);
        return BeanUtil.copyToList(users, UserDetailVO.class);
    }

    @Override
    public String getUserEmailById(Long userId) {
        User userByUserId = userService.getUserByUserId(userId);
        return userByUserId.getEmail();
    }

    @Override
    public ServerResponseEntity<List<UserPublicVO>> getUserByNickname(String nickname) {
        List<UserPublicVO> tutorByNickname = userService.getUserByNickname(nickname);
        return ServerResponseEntity.success(tutorByNickname);
    }
}
