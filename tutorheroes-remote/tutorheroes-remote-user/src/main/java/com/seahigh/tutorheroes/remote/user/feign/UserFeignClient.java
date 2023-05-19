package com.seahigh.tutorheroes.remote.user.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 用户信息feign连接
 */
@FeignClient(value = "tutorheroes-user",contextId = "user")
public interface UserFeignClient {

    /**
     * 根据用户id列表，获取用户信息
     * @param userIds 用户id列表
     * @return 用户列表信息
     */
    @GetMapping(value = "/user/getUserByUserIds")
    ServerResponseEntity<List<UserPublicVO>> getUserByUserIds(@RequestParam("userIds") List<Long> userIds);

    @GetMapping(value = "/user")
    ServerResponseEntity<UserPublicVO> getUserPublicInfoByUserId(@RequestParam("userId") Long userId);

    /**
     * 获取用户数据
     * @param userId
     * @return
     */
    @GetMapping(value = "/user/detail")
    ServerResponseEntity<UserDetailVO> getUserData(@RequestParam("userId")  Long userId);

}
