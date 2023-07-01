package com.seahigh.tutorheroes.activity.controller.web;

import com.seahigh.tutorheroes.activity.DTO.ActivityDTO;
import com.seahigh.tutorheroes.activity.VO.ActivityVO;
import com.seahigh.tutorheroes.activity.service.ActivityService;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/4
 * @description
 */
@RestController
public class ActivityController {
    @Resource
    private ActivityService deliveryService;

    @PostMapping
    public ServerResponseEntity<ActivityVO> createNewDelivery(@Valid @RequestBody ActivityDTO deliveryDTO) {
        return deliveryService.createDelivery(deliveryDTO);
    }

    @GetMapping("/list")
    public ServerResponseEntity<List<ActivityVO>> getActivityList(@RequestParam Long orderId) {
        return deliveryService.getActivityList(orderId);
    }

    @DeleteMapping
    public ServerResponseEntity<String> deleteDelivery(@RequestParam Long deliveryId) {
        return deliveryService.deleteDelivery(deliveryId);
    }

    @PutMapping("/extend-confirm")
    public ServerResponseEntity<String> extendConfirm(@RequestParam Long deliveryId) {
        return ServerResponseEntity.success(deliveryService.extendConfirm(deliveryId));
    }

    @GetMapping("/auto-confirm-time")
    public ServerResponseEntity<Long> getAutoConfirmTime(@RequestParam Long deliveryId) {
        return ServerResponseEntity.success(deliveryService.getAutoConfirmTime(deliveryId));
    }
}
