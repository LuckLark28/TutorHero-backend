package com.seahigh.tutorheroes.business.service;

import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.seahigh.tutorheroes.business.config.WebhookConfig;
import com.seahigh.tutorheroes.common.constants.BusinessTypeEnum;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import com.seahigh.tutorheroes.remote.business.DTO.NewDemandWebhookNotifyDTO;
import com.seahigh.tutorheroes.remote.business.DTO.ServiceGoodsNotificationDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @author wangyonggang
 * @date 2023/6/14
 * @description
 */
@Component
@Slf4j
public class WechatWebhookService {
    @Resource
    private WebhookConfig webhookConfig;

    public void sendNewGoodsMessage(ServiceGoodsNotificationDTO serviceGoodsNotificationDTO) {
        JSONObject article = new JSONObject();
        article.put("title", serviceGoodsNotificationDTO.getTitle());
        article.put("description", String.format("商品id: %s\n搜索关键词: %s\n商品业务类型: %s",
                serviceGoodsNotificationDTO.getId(),
                serviceGoodsNotificationDTO.getSearchTags(),
                serviceGoodsNotificationDTO.getBusinessType()));
        article.put("url", "https://crm.tutorhero.top/business/service");
        article.put("picurl", serviceGoodsNotificationDTO.getImageUrl());

        JSONObject requestBody = _constructRequestBody(article);

        log.info("向群发送消息！req: {}", requestBody.toJSONString());

        Map<String, String> requestHeader = new HashMap<>();
        requestHeader.put("Content-Type", "application/json;");

        try (HttpResponse execute = HttpUtil.createPost(webhookConfig.getNewGoodsRobotHook())
                .body(requestBody.toJSONString())
                .addHeaders(requestHeader)
                .execute()) {
            log.info("向群发送消息成功！resp: {}", execute.body());
        }
    }

    public void sendNewDemandMessage(NewDemandWebhookNotifyDTO newDemandWebhookNotifyDTO) {
        JSONObject article = new JSONObject();
        article.put("title", "新需求发布");

        Long deadline = newDemandWebhookNotifyDTO.getDeadline();

        article.put("description", String.format("业务类型: %s\n专业方向: %s\n需求详情: %s\nDeadline: %s\n预算: %s",
                BusinessTypeEnum.getByValue(newDemandWebhookNotifyDTO.getBusinessType()).getName(),
                newDemandWebhookNotifyDTO.getCourseCategoryName(),
                newDemandWebhookNotifyDTO.getDescription(),
                deadline == null ? "没有截止日期" : TimeUtils.tsToStr(deadline),
                newDemandWebhookNotifyDTO.getBudget() == null ? "没有预算" : newDemandWebhookNotifyDTO.getBudget() + "元"));
        article.put("url", "https://crm.tutorhero.top/business/demand");
//        article.put("picurl", newDemandWebhookNotifyDTO.getImageUrl());

        JSONObject requestBody = _constructRequestBody(article);

        log.info("向群发送消息！req: {}", requestBody.toJSONString());

        Map<String, String> requestHeader = new HashMap<>();
        requestHeader.put("Content-Type", "application/json;");

        try (HttpResponse execute = HttpUtil.createPost(webhookConfig.getNewDemandRobotHook())
                .body(requestBody.toJSONString())
                .addHeaders(requestHeader)
                .execute()) {
            log.info("向群发送消息成功！resp: {}", execute.body());
        }

    }

    private JSONObject _constructRequestBody(JSONObject article) {
        JSONArray articles = new JSONArray();
        articles.add(article);
        JSONObject news = new JSONObject();
        news.put("articles", articles);
        JSONObject reqeustBody = new JSONObject();
        reqeustBody.put("msgtype", "news");
        reqeustBody.put("news", news);
        return reqeustBody;
    }
}
