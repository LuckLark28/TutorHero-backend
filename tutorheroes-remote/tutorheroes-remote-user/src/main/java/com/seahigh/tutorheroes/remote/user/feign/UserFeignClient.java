package com.seahigh.tutorheroes.remote.user.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * 用户信息feign连接
 */
@FeignClient(value = "tutorheroes-user",contextId = "user")
public interface UserFeignClient {

    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/user")
    UserPublicVO getUserPublicInfoByUserId(@RequestParam("userId") Long userId);

    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/public-user-infos")
    List<UserPublicVO> getUserPublicInfosByIds(@RequestParam("userIds") List<Long> userIds);

    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/user-list")
    List<UserDetailVO> getUserDetailInfosByIds(@RequestParam("userIds") List<Long> userIds);

    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/email")
    String getUserEmailById(@RequestParam("userIds") Long userId);

    @GetMapping(FEIGN_INSIDE_URL_PREFIX + "/insider/by-nickname")
    ServerResponseEntity<List<UserPublicVO>> getUserByNickname(@RequestParam("nickname") String nickname);
}
