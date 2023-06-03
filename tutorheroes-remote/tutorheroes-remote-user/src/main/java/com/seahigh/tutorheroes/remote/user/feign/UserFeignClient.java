package com.seahigh.tutorheroes.remote.user.feign;

import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.user.DTO.UserQueryDTO;
import com.seahigh.tutorheroes.remote.user.VO.UserDetailVO;
import com.seahigh.tutorheroes.remote.user.VO.UserPublicVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * 用户信息feign连接
 */
@FeignClient(value = "tutorheroes-user",contextId = "user")
public interface UserFeignClient {

    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/user")
    ServerResponseEntity<UserPublicVO> getUserPublicInfoByUserId(@RequestParam("userId") Long userId);

    @RequestMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/user-list")
    ServerResponseEntity<List<UserPublicVO>> getUserPublicInfosByIds(@RequestParam("userIds") List<Long> userIds);
}
