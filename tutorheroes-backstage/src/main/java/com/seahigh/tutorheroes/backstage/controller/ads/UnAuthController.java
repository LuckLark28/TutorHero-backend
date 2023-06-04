package com.seahigh.tutorheroes.backstage.controller.ads;

import com.mysql.jdbc.log.Log;
import com.seahigh.tutorheroes.backstage.VO.BannerVO;
import com.seahigh.tutorheroes.backstage.service.ads.BannerService;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/2
 * @description
 */
@RestController
@RequestMapping("/ua")
@Slf4j
public class UnAuthController {
    @Resource
    private BannerService bannerService;

    @GetMapping("/banner")
    public ServerResponseEntity<List<BannerVO>> getBannerList(@RequestParam String pageUrl) {
        return bannerService.getBannerList(pageUrl);
    }
}
