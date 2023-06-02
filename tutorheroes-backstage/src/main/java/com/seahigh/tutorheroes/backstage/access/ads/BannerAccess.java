package com.seahigh.tutorheroes.backstage.access.ads;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.backstage.DTO.ads.BannerDTO;
import com.seahigh.tutorheroes.backstage.access.mapper.ads.BannerMapper;
import com.seahigh.tutorheroes.backstage.constant.BannerStatusEnum;
import com.seahigh.tutorheroes.backstage.model.ads.Banner;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.common.database.util.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/1
 * @description
 */
@Repository
public class BannerAccess {
    @Resource
    private BannerMapper bannerMapper;

    private final BaseQueryWrapperFactory<Banner> queryWrapperFactory = new BaseQueryWrapperFactory<>();

    private final PageUtil<Banner, BannerDTO> pageUtil = new PageUtil<>();


    public Banner createBanner(Banner banner) {
        bannerMapper.insert(banner);
        return banner;
    }

    public Boolean updateById(Banner banner) {
        return bannerMapper.updateById(banner) > 0;
    }

    public Boolean deleteById(Long bannerId) {
        return bannerMapper.deleteById(bannerId) > 0;
    }

    public List<Banner> retrieveValidBannerList(String pageUrl) {
        QueryWrapper<Banner> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("trigger_url", pageUrl);
        queryWrapper.eq("status", BannerStatusEnum.NORMAL.getValue());
        queryWrapper.last("limit 5");
        return bannerMapper.selectList(queryWrapper);
    }

    public List<Banner> retrieveValidBannerList() {
        QueryWrapper<Banner> queryWrapper = queryWrapperFactory.getQueryWrapper();
        queryWrapper.eq("status", BannerStatusEnum.NORMAL.getValue());
        queryWrapper.last("limit 5");
        return bannerMapper.selectList(queryWrapper);
    }

    public Page<Banner> retrieveBannerPageWithSortAsc(PageDTO pageDTO, BannerDTO bannerDTO) {
        Page<Banner> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        pageDTO.setColumns(new String[]{"sort"});
        pageDTO.setOrders(new String[]{PageDTO.ASC});
        QueryWrapper<Banner> queryWrapper = pageUtil.retrievePage(pageDTO, bannerDTO);
        return bannerMapper.selectPage(page, queryWrapper);
    }
}
