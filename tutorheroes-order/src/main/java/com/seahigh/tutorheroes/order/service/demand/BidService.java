package com.seahigh.tutorheroes.order.service.demand;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.VO.PageVO;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.order.DTO.demand.BidDTO;
import com.seahigh.tutorheroes.order.VO.demand.BidVO;
import com.seahigh.tutorheroes.order.access.demand.BidAccess;
import com.seahigh.tutorheroes.order.access.demand.DemandAccess;
import com.seahigh.tutorheroes.order.constant.demand.DemandStatusEnum;
import com.seahigh.tutorheroes.order.model.demand.Bid;
import com.seahigh.tutorheroes.order.model.demand.Demand;
import com.seahigh.tutorheroes.order.util.DemandBeanUtil;
import com.seahigh.tutorheroes.security.AuthUserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
@Slf4j
public class BidService {
    @Resource
    private BidAccess bidAccess;
    @Resource
    private DemandAccess demandAccess;
    @Resource
    private DemandBeanUtil demandBeanUtil;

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
            BidVO bidVO = demandBeanUtil.mapModelToBidVO(bid, null);
            bidVOList.add(bidVO);
        }
        return bidVOList;
    }

    public PageVO<BidVO> getBidsByTutorId(PageDTO pageDTO, Long tutorId, Integer bidStatus) {
        Page<Bid> bidPage = bidAccess.retrieveBidsPage(pageDTO, tutorId, bidStatus);
        PageVO<BidVO> pageVO = new PageVO<>();
        pageVO.setTotal(bidPage.getTotal());
        pageVO.setCurrent(bidPage.getCurrent());
        if (bidPage.getRecords().size() == 0) {
            pageVO.setList(Collections.emptyList());
            return pageVO;
        }
        List<Bid> records = bidPage.getRecords();
        pageVO.setList(demandBeanUtil._mapModelToBidVO(records, true));
        return pageVO;
    }
}
