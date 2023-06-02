package com.seahigh.tutorheroes.backstage.service.ads;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.backstage.DTO.ads.BannerDTO;
import com.seahigh.tutorheroes.backstage.VO.BannerVO;
import com.seahigh.tutorheroes.backstage.access.ads.BannerAccess;
import com.seahigh.tutorheroes.backstage.constant.BannerStatusEnum;
import com.seahigh.tutorheroes.backstage.model.ads.Banner;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/1
 * @description
 */
@Service
public class BannerService {
    @Resource
    private BannerAccess bannerAccess;

    public ServerResponseEntity<BannerVO> createBanner(BannerDTO bannerDTO) {
        Banner banner = BeanUtil.copyProperties(bannerDTO, Banner.class);
        bannerAccess.createBanner(banner);
        BannerVO bannerVO = BeanUtil.copyProperties(banner, BannerVO.class);
        bannerVO.setStatus(BannerStatusEnum.getNameByValue(Integer.valueOf(bannerVO.getStatus())));
        return ServerResponseEntity.success(bannerVO);
    }

    public ServerResponseEntity<String> updateBanner(BannerDTO bannerDTO) {
        Banner banner = BeanUtil.copyProperties(bannerDTO, Banner.class);
        if (bannerAccess.updateById(banner)) {
            return ServerResponseEntity.success("更新成功");
        }
        return ServerResponseEntity.showFailMsg("更新失败");
    }

    public ServerResponseEntity<String> deleteBanner(Long bannerId) {
        if (bannerAccess.deleteById(bannerId)) {
            return ServerResponseEntity.success("删除成功");
        }
        return ServerResponseEntity.showFailMsg("删除失败");
    }

    public ServerResponseEntity<List<BannerVO>> getBannerList(String pageUrl) {
        List<Banner> banners = bannerAccess.retrieveValidBannerList(pageUrl);
        if (banners.size() == 0) {
            banners = bannerAccess.retrieveValidBannerList();
        }

        return ServerResponseEntity.success(_mapBannerToVO(banners));
    }

    public ServerResponseEntity<PageVO<BannerVO>> getBannerPage(PageDTO pageDTO, BannerDTO bannerDTO) {
        Page<Banner> page = bannerAccess.retrieveBannerPageWithSortAsc(pageDTO, bannerDTO);
        List<Banner> records = page.getRecords();
        List<BannerVO> bannerVOList = _mapBannerToVO(records);
        PageVO<BannerVO> pageVO = new PageVO<>();
        BeanUtil.copyProperties(page, pageVO);
        pageVO.setList(bannerVOList);
        return ServerResponseEntity.success(pageVO);
    }

    private List<BannerVO> _mapBannerToVO(List<Banner> banners) {
        List<BannerVO> bannerVOList = BeanUtil.copyToList(banners, BannerVO.class);
        for (BannerVO bannerVO : bannerVOList) {
            bannerVO.setStatus(BannerStatusEnum.getNameByValue(Integer.valueOf(bannerVO.getStatus())));
        }
        return bannerVOList;
    }
}
