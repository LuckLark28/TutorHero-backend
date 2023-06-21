package com.seahigh.tutorheroes.order.service.demand;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.demand.BidDTO;
import com.seahigh.tutorheroes.order.VO.demand.BidVO;
import com.seahigh.tutorheroes.order.VO.demand.DemandVO;
import com.seahigh.tutorheroes.order.access.demand.BidAccess;
import com.seahigh.tutorheroes.order.access.demand.DemandAccess;
import com.seahigh.tutorheroes.order.constant.demand.BidStatusEnum;
import com.seahigh.tutorheroes.order.constant.demand.DemandBudgetCurrencyEnum;
import com.seahigh.tutorheroes.order.constant.demand.DemandStatusEnum;
import com.seahigh.tutorheroes.order.constant.demand.DemandTypeEnum;
import com.seahigh.tutorheroes.order.model.demand.Bid;
import com.seahigh.tutorheroes.order.model.demand.Demand;
import com.seahigh.tutorheroes.remote.university.VO.CourseCategoryVO;
import com.seahigh.tutorheroes.remote.university.VO.UniversityBasicInfoVO;
import com.seahigh.tutorheroes.remote.university.feign.UniversityFeignClient;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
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

    public ServerResponseEntity<String> createBid(BidDTO bidDTO){
        Demand demand = demandAccess.retrieveDemandById(bidDTO.getDemandId());
        // 判断当前demand是否已经与其他导师匹配或超时
        if (demand.getStatus().equals(DemandStatusEnum.BID_ACCEPTED.value)) {
            return ServerResponseEntity.showFailMsg("当前需求已经与导师匹配");
        } else if (demand.getStatus().equals(DemandStatusEnum.TIME_OUT.value)) {
            return ServerResponseEntity.showFailMsg("当前需求已过期");
        }

        Bid bid = BeanUtil.copyProperties(bidDTO, Bid.class);
        bid.setTutorId(AuthUserContext.get().getId());
        bidAccess.insertBid(bid);
        return ServerResponseEntity.success("OK!");
    }

    public List<BidVO> getBidsByDemandId(Long demandId) {
        List<Bid> bids = bidAccess.retrieveBidsByDemandId(demandId);
        List<BidVO> bidVOList = new ArrayList<>();
        for (Bid bid : bids) {
            BidVO bidVO = _mapBidToBidVO(bid);
            bidVOList.add(bidVO);
        }
        return bidVOList;
    }

    @Transactional
    public ServerResponseEntity<String> acceptBid(Long bidId) {
        Bid bid = bidAccess.retrieveBidById(bidId);
        if (Objects.equals(bid.getStatus(), BidStatusEnum.ACCEPTED.getValue())) {
            return ServerResponseEntity.showFailMsg("当前竞标已被接受");
        }
        Demand demand = demandAccess.retrieveDemandById(bid.getDemandId());
        if (Objects.equals(demand.getStatus(), DemandStatusEnum.BID_ACCEPTED.value)) {
            return ServerResponseEntity.showFailMsg("当前需求已经与导师匹配");
        } else if (Objects.equals(demand.getStatus(), DemandStatusEnum.TIME_OUT.value)) {
            return ServerResponseEntity.showFailMsg("当前需求已过期");
        }

        // 修改 bid 状态
//        bid.setStatus(BidStatusEnum.ACCEPTED.getValue());
//        bidAccess.updateBidStatus(bidId, BidStatusEnum.ACCEPTED.getValue());
        // 修改 demand 的剩下 bid 为 declined
//        // 修改 demand 状态
//        demand.setStatus(DemandStatusEnum.BID_ACCEPTED.value);
//        demandAccess.updateDemandById(demand);

        return null;
    }

    public Bid getBidById(Long bidId) { return bidAccess.retrieveBidById(bidId); }

    public Demand getDemandById(Long demandId) { return demandAccess.retrieveDemandById(demandId); }

    public void updateDemandById(Demand demand) { demandAccess.updateDemandById(demand); }

    public BidVO getBid(Long bidId) {
        Bid bid = bidAccess.retrieveBidById(bidId);
        return _mapBidToBidVO(bid);
    }

    public ServerResponseEntity<PageVO<DemandVO>> getHasBidDemandsByTutorId(PageDTO pageDTO, Long tutorId, Integer status) {
        bidAccess.retrieveBidById()
        return null;
    }

    public ServerResponseEntity<PageVO<BidVO>> getBidsByTutorId(PageDTO pageDTO, Long tutorId, Integer bidStatus) {
        Page<Bid> bidPage = bidAccess.retrieveBidsPage(pageDTO, tutorId, bidStatus);
        PageVO<BidVO> pageVO = new PageVO<>();
        pageVO.setTotal(bidPage.getTotal());
        pageVO.setCurrent(bidPage.getCurrent());
        if (bidPage.getRecords().size() == 0) {
            pageVO.setList(Collections.emptyList());
            return ServerResponseEntity.success(pageVO);
        }
        List<Bid> records = bidPage.getRecords();
        pageVO.setList(_mapBidToBidVO(records, true));

        return null;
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

    private List<BidVO> _mapBidToBidVO(List<Bid> bids, Boolean includingDemand) {
        if (includingDemand) {
            List<Long> demandIds = bids.stream().map(Bid::getDemandId).collect(Collectors.toList());
            List<Demand> demands = demandAccess.retrieveDemandById(demandIds);

        }

        return bids.stream().map(this::_mapBidToBidVO).collect(Collectors.toList());
    }
}
