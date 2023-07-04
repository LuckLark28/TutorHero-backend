package com.seahigh.tutorheroes.activity.controller.web;

import com.seahigh.tutorheroes.activity.DTO.ActivityDTO;
import com.seahigh.tutorheroes.activity.VO.ActivityVO;
import com.seahigh.tutorheroes.activity.service.ActivityService;
import com.seahigh.tutorheroes.common.constants.SystemTypeEnum;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.order.VO.OrderBasicInfoVO;
import com.seahigh.tutorheroes.remote.order.feign.OrderFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * @author wangyonggang
 * @date 2023/6/4
 * @description
 */
@RestController
public class ActivityController {
    @Resource
    private ActivityService deliveryService;
    @Resource
    private OrderFeignClient orderFeignClient;

    @PostMapping
    public ServerResponseEntity<ActivityVO> createNewActivity(@Valid @RequestBody ActivityDTO activityDTO) {
        return ServerResponseEntity.success(deliveryService.createActivity(activityDTO));
    }

    @GetMapping("/list")
    public ServerResponseEntity<List<ActivityVO>> getActivityList(@RequestParam Long orderId) {
        OrderBasicInfoVO data = orderFeignClient.getOrderBasicInfo(orderId).getData();
        if (data == null) {
            return ServerResponseEntity.showFailMsg("订单异常！");
        } else if (!SystemTypeEnum.PLATFORM.value().equals(AuthUserContext.get().getSysType()) && !Objects.equals(data.getCustomerId(), AuthUserContext.get().getId()) && !Objects.equals(data.getTutorId(), AuthUserContext.get().getId())) {
            return ServerResponseEntity.showFailMsg("无权查看！");
        }
        return ServerResponseEntity.success(deliveryService.getActivityList(orderId));
    }
}
