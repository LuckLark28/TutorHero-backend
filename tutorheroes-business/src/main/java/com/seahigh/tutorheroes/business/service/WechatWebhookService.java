package com.seahigh.tutorheroes.business.service;

import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.seahigh.tutorheroes.business.config.WebhookConfig;
import com.seahigh.tutorheroes.remote.business.DTO.ServiceGoodsNotificationDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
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

    public String sendNewGoodsMessage(ServiceGoodsNotificationDTO serviceGoodsNotificationDTO) {
        JSONObject article = new JSONObject();
        article.put("title", serviceGoodsNotificationDTO.getTitle());
        article.put("description", String.format("商品id: %s\n搜索关键词: %s\n商品业务类型: %s",
                serviceGoodsNotificationDTO.getId(),
                serviceGoodsNotificationDTO.getSearchTags(),
                serviceGoodsNotificationDTO.getBusinessType()));
        article.put("url", "https://crm.tutorhero.top/business/service");
        article.put("picurl", serviceGoodsNotificationDTO.getImageUrl());


        JSONArray articles = new JSONArray();
        articles.add(article);

        JSONObject news = new JSONObject();
        news.put("articles", articles);

        JSONObject reqeustBody = new JSONObject();
        reqeustBody.put("msgtype", "news");
        reqeustBody.put("news", news);

        log.info("向群发送消息！req: {}", reqeustBody.toJSONString());

        Map<String, String> requestHeader = new HashMap<>();
        requestHeader.put("Content-Type", "application/json;");

        try (HttpResponse execute = HttpUtil.createPost(webhookConfig.getNewGoodsRobotHook())
                .body(reqeustBody.toJSONString())
                .addHeaders(requestHeader)
                .execute()) {
            log.info("向群发送消息成功！resp: {}", execute.body());
            return execute.body();
        }
    }
}
