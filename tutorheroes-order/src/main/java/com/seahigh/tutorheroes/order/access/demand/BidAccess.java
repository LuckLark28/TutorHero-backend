package com.seahigh.tutorheroes.order.access.demand;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seahigh.tutorheroes.common.database.DTO.PageDTO;
import com.seahigh.tutorheroes.common.database.mybatis.wrapper.BaseQueryWrapperFactory;
import com.seahigh.tutorheroes.order.access.mapper.demand.BidMapper;
import com.seahigh.tutorheroes.order.model.demand.Bid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
@Slf4j
public class BidAccess {
    @Resource
    private BidMapper bidMapper;

    private final BaseQueryWrapperFactory<Bid> queryFactory = new BaseQueryWrapperFactory<>();

    public Bid insertBid(Bid bid){
        bidMapper.insert(bid);
        return bid;
    }

    public Bid retrieveBidById(Long id) { return bidMapper.selectById(id); }

    public List<Bid> retrieveBidsByDemandId(Long demandId) {
        QueryWrapper<Bid> bidQueryWrapper = queryFactory.getQueryWrapper()
                .eq("demand_id", demandId)
                .orderByDesc("time_created");
        return bidMapper.selectList(bidQueryWrapper);
    }

    public void updateBidStatus(Long bidId, Integer status) {
        Bid bid = new Bid();
        bid.setId(bidId);
        bid.setStatus(status);
        bidMapper.updateById(bid);
    }

    public void updateBidStatus(List<Long> bidIds, Integer status) {
        QueryWrapper<Bid> queryWrapper = queryFactory.getQueryWrapper();
        queryWrapper.in("id", bidIds);
        Bid bid = new Bid();
        bid.setStatus(status);
        bidMapper.update(bid, queryWrapper);
    }

    public Page<Bid> retrieveBidsPage(PageDTO pageDTO, Long tutorId, Integer bidStatus) {
        Page<Bid> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());
        QueryWrapper<Bid> bidQueryWrapper = queryFactory.getQueryWrapper()
                .eq("tutor_id", tutorId)
                .eq(bidStatus != -1, "status", bidStatus)
                .orderByDesc("time_created");
        return bidMapper.selectPage(page, bidQueryWrapper);
    }

//    public Page<Bid> retrieveBidsByTutorId(PageDTO pageDTO, Long tutorId,)
}
