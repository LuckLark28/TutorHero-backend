package com.seahigh.tutorheroes.business.controller.backstage;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.seahigh.tutorheroes.business.DTO.ChatMessageQueryDTO;
import com.seahigh.tutorheroes.business.VO.ChatMessageVO;
import com.seahigh.tutorheroes.business.constant.ChatMessageObjectNames;
import com.seahigh.tutorheroes.business.model.ChatMessage;
import com.seahigh.tutorheroes.business.service.RongCloudService;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/7/3
 * @description
 */
@RestController("BackstageRongCloudController")
@RequestMapping("/backstage")
@Slf4j
public class RongCloudController {
    @Resource
    private RongCloudService rongCloudService;

    @GetMapping("/im/sync-message")
    public ServerResponseEntity<List<ChatMessageVO>> getChatHistory(@Valid ChatMessageQueryDTO queryDTO) {
        log.info("getChatHistory: {}", queryDTO);

        return ServerResponseEntity.success(rongCloudService.getChatMessages(queryDTO));
    }
}
