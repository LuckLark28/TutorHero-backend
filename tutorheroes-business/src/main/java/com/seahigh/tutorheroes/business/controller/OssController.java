package com.seahigh.tutorheroes.business.controller;

import com.qiniu.common.QiniuException;
import com.qiniu.storage.BucketManager;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.util.Auth;
import com.qiniu.util.StringMap;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.business.config.OSSConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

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
    public ServerResponseEntity<String> getTokens() {
        log.info(ossConfig.toString());
        final Auth auth = Auth.create(ossConfig.getAccessKey(), ossConfig.getSecretKey());
        final String bucket = ossConfig.getBucket();
        log.info(ossConfig.toString());
        log.info("请求 qiniu token");
        StringMap putPolicy = new StringMap();
        putPolicy.put("returnBody", "{\"hash\":\"$(etag)\",\"bucket\":\"$(bucket)\",\"fsize\":$(fsize),\"fname\":\"$(fname)\",\"mimeType\":\"$(mimeType)\",\"key\": \"$(key)\"}");
        long expireSeconds = 3600;
        String token = auth.uploadToken(bucket, null, expireSeconds, putPolicy);
        log.info("返回 token: {}", token);
        return ServerResponseEntity.success(token);
    }

    @DeleteMapping
    public ServerResponseEntity<String> delete(@RequestParam String key) {
        log.info("删除 {}", key);
        Configuration configuration = new Configuration(Region.regionCnEast2());
        final Auth auth = Auth.create(ossConfig.getAccessKey(), ossConfig.getSecretKey());
        final String bucket = ossConfig.getBucket();

        BucketManager bucketManager = new BucketManager(auth, configuration);

        try {
            bucketManager.delete(bucket, key);
            return ServerResponseEntity.success("删除成功");
        } catch (QiniuException e) {
            e.printStackTrace();
        }
        return ServerResponseEntity.showFailMsg("删除失败");
    }


}
