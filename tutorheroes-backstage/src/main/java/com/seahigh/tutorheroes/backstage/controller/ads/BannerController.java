package com.seahigh.tutorheroes.backstage.controller.ads;

import com.seahigh.tutorheroes.backstage.DTO.ads.BannerDTO;
import com.seahigh.tutorheroes.backstage.VO.BannerVO;
import com.seahigh.tutorheroes.backstage.constant.BannerStatusEnum;
import com.seahigh.tutorheroes.backstage.service.ads.BannerService;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/1
 * @description
 */
@RestController
@RequestMapping("/banner")
@Slf4j
public class BannerController {
    @Resource
    private BannerService bannerService;

    @PostMapping
    public ServerResponseEntity<BannerVO> addBanner(@Valid @RequestBody BannerDTO bannerDTO) {
        if (bannerDTO.getId() != null) {
            return ServerResponseEntity.showFailMsg("错误传参");
        }
        // 前端传的 status 是字符串，比如 全部、上架、下架，需要转换成数字
        if (bannerDTO.getStatus() != null) {
            bannerDTO.setStatus(BannerStatusEnum.getEnumByName(bannerDTO.getStatus()).getValue().toString());
        }
        return bannerService.createBanner(bannerDTO);
    }
    @PutMapping
    public ServerResponseEntity<String> updateBanner(@RequestBody BannerDTO bannerDTO) {
        if (bannerDTO.getId() == null) {
            return ServerResponseEntity.showFailMsg("id 不能为空");
        }
        // 前端传的 status 是字符串，比如 全部、上架、下架，需要转换成数字
        if (bannerDTO.getStatus() != null) {
            bannerDTO.setStatus(BannerStatusEnum.getEnumByName(bannerDTO.getStatus()).getValue().toString());
        }
        return bannerService.updateBanner(bannerDTO);
    }

    @DeleteMapping
    public ServerResponseEntity<String> deleteBanner(@RequestParam Long bannerId) {
        return bannerService.deleteBanner(bannerId);
    }

    @GetMapping("/page")
    public ServerResponseEntity<PageVO<BannerVO>> getBannerList(@Valid PageDTO pageDTO, BannerDTO bannerDTO) {
        // 前端传的 status 是字符串，比如 已上架、已下架，需要转换成数字
        if (bannerDTO.getStatus() != null) {
            if (bannerDTO.getStatus().equals("全部")) {
                bannerDTO.setStatus(null);
            } else {
                bannerDTO.setStatus(BannerStatusEnum.getEnumByName(bannerDTO.getStatus()).getValue().toString());
            }
        }
        return bannerService.getBannerPage(pageDTO, bannerDTO);
    }
}
