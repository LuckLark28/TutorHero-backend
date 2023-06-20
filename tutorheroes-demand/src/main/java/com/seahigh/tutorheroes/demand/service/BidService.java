package com.seahigh.tutorheroes.demand.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.demand.VO.BidVO;
import com.seahigh.tutorheroes.demand.VO.DemandBasicVO;
import com.seahigh.tutorheroes.demand.access.BidAccess;
import com.seahigh.tutorheroes.demand.access.DemandAccess;
import com.seahigh.tutorheroes.demand.constant.DemandBudgetCurrencyEnum;
import com.seahigh.tutorheroes.demand.constant.DemandTypeEnum;
import com.seahigh.tutorheroes.demand.model.Bid;
import com.seahigh.tutorheroes.demand.model.Demand;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BidService {
    @Resource
    private BidAccess bidAccess;

    @Resource
    private DemandAccess demandAccess;

    @Resource
    private UniversityFeignClient universityFeignClient;

    public void createBid(Bid bid){
        bidAccess.insertBid(bid);
    }

    public Bid getBidById(Long bidId) { return bidAccess.retrieveBidById(bidId); }

    public Demand getDemandById(Long demandId) { return demandAccess.retrieveDemandById(demandId); }

    public void updateDemandById(Demand demand) { demandAccess.updateDemandById(demand); }

    public BidVO getBid(Long bidId) {
        Bid bid = bidAccess.retrieveBidById(bidId);
        return _mapBidToBidVO(bid);
    }

    private BidVO _mapBidToBidVO(Bid bid) {
        BidVO bidVO = BeanUtil.copyProperties(bid, BidVO.class);
        Demand demand = demandAccess.retrieveDemandById(bid.getDemandId());
        DemandBasicVO demandBasicVO = BeanUtil.copyProperties(demand, DemandBasicVO.class);
        demandBasicVO.setType(Objects.requireNonNull(DemandTypeEnum.getByValue(Integer.valueOf(demand.getType()))).name);
        // Map courseCategoryId to abilities.
        CourseCategoryVO courseCategoryVO = universityFeignClient.getCourseCategoryById(demand.getCourseCategoryId()).getData();
        demandBasicVO.setAbility(courseCategoryVO);
        // Map universityId from Demand to UniversityBasicInfoVO
        if(demand.getUniversityId() != null && demand.getUniversityId() != 0) {
            UniversityBasicInfoVO universityBasicInfoVO = universityFeignClient.getUniversityBasicInfo(demand.getUniversityId()).getData();
            demandBasicVO.setUniversity(universityBasicInfoVO);
        }
        // Copy budgetCurrency from Integer to String
        demandBasicVO.setBudgetCurrency(Objects.requireNonNull(DemandBudgetCurrencyEnum.getByValue(demand.getBudgetCurrency())).currency);
        bidVO.setDemand(demandBasicVO);
        return bidVO;
    }

    public List<BidVO> getBidsByDemandId(Long demandId) {
        List<Bid> bids = bidAccess.retrieveBidsByDemandId(demandId);
        return bids.stream().map(this::_mapBidToBidVO).collect(Collectors.toList());
    }
}
