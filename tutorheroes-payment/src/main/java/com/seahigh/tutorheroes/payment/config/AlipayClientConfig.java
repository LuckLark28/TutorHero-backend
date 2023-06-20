package com.seahigh.tutorheroes.payment.config;

import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.DefaultAlipayClient;
import lombok.Data;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author wangyonggang
 * @date 2023/5/18
 * @description
 */
@RefreshScope
@Configuration
@Data
@Slf4j
public class AlipayClientConfig {
    // 商户appid
    @Value("${alipay.app-id}")
    private String APPID;
    @Value("${alipay.seller-id}")
    private String SELLER_ID;
    // 私钥 pkcs8格式的
    @Value("${alipay.app-private-key}")
    private String RSA_PRIVATE_KEY;
    // 服务器异步通知页面路径 需http://或者https://格式的完整路径，不能加?id=123这类自定义参数，必须外网可以正常访问
    @Value("${alipay.notify-url}")
    private String notify_url;
    // 页面跳转同步通知页面路径 需http://或者https://格式的完整路径，不能加?id=123这类自定义参数，必须外网可以正常访问 商户可以自定义同步跳转地址
    @Value("${alipay.return-url}")
    private String return_url;
    // 请求网关地址
    @Value("${alipay.gateway-url}")
    private String URL;
    // 编码
    @Value("${alipay.charset}")
    private String CHARSET;
    // 返回格式
    @Value("${alipay.format}")
    private String FORMAT;
    // 支付宝公钥证书
    @Value("${alipay.alipay-public-cert-path}")
    private String ALIPAY_PUBLIC_KEY;
    // 支付宝根证书
    @Value("${alipay.alipay-root-cert-path}")
    private String ALIPAY_ROOT_CERT_PATH;
    @Value("${alipay.app-cert-path}")
    private String APP_CERT_PATH;
    // 日志记录目录定义在 logFile 中
    private String log_path = "/log";
    // RSA2
    @Value("${alipay.sign-type}")
    private String SIGNTYPE;
//    @Value("${alipay.aes-key}")
//    private String AES_KEY;
    
    @Bean
    @SneakyThrows
    public AlipayClient alipayClient() {
        AlipayConfig alipayConfig = new AlipayConfig();
        //设置网关地址
        alipayConfig.setServerUrl(URL);
        //设置应用ID
        alipayConfig.setAppId(APPID);
        //设置应用私钥
        alipayConfig.setPrivateKey(RSA_PRIVATE_KEY);
        //设置请求格式，固定值json
        alipayConfig.setFormat(FORMAT);
        //设置字符集
        alipayConfig.setCharset(CHARSET);
        //设置签名类型
        alipayConfig.setSignType(SIGNTYPE);
        //设置应用公钥证书路径
        alipayConfig.setAppCertPath(APP_CERT_PATH);
        //设置支付宝公钥证书路径
        alipayConfig.setAlipayPublicCertPath(ALIPAY_PUBLIC_KEY);
        //设置支付宝根证书路径
        alipayConfig.setRootCertPath(ALIPAY_ROOT_CERT_PATH);
        // 设置AES密钥
//        alipayConfig.setEncryptKey(AES_KEY);
//        alipayConfig.setEncryptType("AES");
        //构造client
        return new DefaultAlipayClient(alipayConfig);
    }
}
