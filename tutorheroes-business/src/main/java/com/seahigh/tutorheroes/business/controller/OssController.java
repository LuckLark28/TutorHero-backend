package com.seahigh.tutorheroes.business.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.lang.generator.SnowflakeGenerator;
import com.alibaba.nacos.common.utils.UuidUtils;
import com.qiniu.common.QiniuException;
import com.qiniu.storage.BucketManager;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.util.Auth;
import com.qiniu.util.StringMap;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.business.config.OSSConfig;
import com.seahigh.tutorheroes.common.utils.IUUIDUtil;
import com.seahigh.tutorheroes.common.utils.TimeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @author wangyonggang
 * @date 2023/4/26
 * @description
 */
@Slf4j
@RestController
@RequestMapping("/oss")
public class OssController {
    @Resource
    private OSSConfig ossConfig;

    @GetMapping("/token")
    public ServerResponseEntity<Map<String, String>> getTokens(@RequestParam String fileName) {
        final Auth auth = Auth.create(ossConfig.getAccessKey(), ossConfig.getSecretKey());
        final String bucket = ossConfig.getBucket();

        log.info(fileName);
        // 文件名不能有空格，不能有逗号
        fileName = fileName.replace(" ", "_").replace(",", "-");
        String[] split = fileName.split("\\.");
        String fileExtension = split[split.length-1];
        String toSaveFileName = fileName.replace("." + fileExtension, "");
        fileName = String.format("%s/%s/%s/%s", DateUtil.date().year(), DateUtil.date().month(), DateUtil.date().dayOfMonth(), toSaveFileName + "_" + IUUIDUtil.generateUUID() + "." + fileExtension);

        StringMap putPolicy = new StringMap();
        putPolicy.put("returnBody", String.format("{\"hash\":\"$(etag)\",\"bucket\":\"$(bucket)\",\"fsize\":$(fsize),\"fname\":\"$(fname)\",\"mimeType\":\"$(mimeType)\",\"key\": \"%s\"}", fileName));
        long expireSeconds = 3600;

        String token = auth.uploadToken(bucket, fileName, expireSeconds, putPolicy);
        log.info("返回 token: {}", token);

        Map<String, String> res = new HashMap<>();
        res.put("token", token);
        res.put("key", fileName);
        return ServerResponseEntity.success(res);
    }

    @DeleteMapping
    public ServerResponseEntity<String> delete(@RequestParam List<String> keys) {
        log.info("删除 {}", keys);
        Configuration configuration = new Configuration(Region.regionCnEast2());
        final Auth auth = Auth.create(ossConfig.getAccessKey(), ossConfig.getSecretKey());
        final String bucket = ossConfig.getBucket();

        BucketManager bucketManager = new BucketManager(auth, configuration);

        try {
            for (String key : keys) {
                bucketManager.delete(bucket, key);
            }
            return ServerResponseEntity.success("删除成功");
        } catch (QiniuException e) {
            e.printStackTrace();
        }
        return ServerResponseEntity.showFailMsg("删除失败");
    }


}
