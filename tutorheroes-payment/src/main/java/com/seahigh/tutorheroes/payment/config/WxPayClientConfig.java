package com.seahigh.tutorheroes.payment.config;

import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author wangyonggang
 * @date 2023/6/8
 * @description
 */
@RefreshScope
@Configuration
@Data
@Slf4j
public class WxPayClientConfig {

    @Value("${wxpay.mch-id}")
    private String merchantId;

    @Value("${wxpay.mch-serial-no}")
    private String merchantSerialNumber;

    @Value("${wxpay.private-key-path}")
    private String PrivateKeyPath;

    @Value("${wxpay.api-v3-key}")
    private String apiV3Key;

    @Value("${wxpay.app-id}")
    private String appId;

    @Value("${wxpay.domain}")
    private String domain;

    @Value("${wxpay.notify-url}")
    private String notifyUrl;

    @Bean
    public Config getConfig() {
        return new RSAAutoCertificateConfig.Builder()
                        .merchantId(this.merchantId)
                        .privateKeyFromPath(this.PrivateKeyPath)
                        .merchantSerialNumber(this.merchantSerialNumber)
                        .apiV3Key(apiV3Key)
                        .build();
    }

    @Bean
    public NativePayService getWxpayClient(Config config) {
        // 构建service
        return new NativePayService.Builder().config(config).build();
    }

}
