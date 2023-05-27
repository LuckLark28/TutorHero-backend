package com.seahigh.tutorheroes.demand.access;

import com.seahigh.tutorheroes.demand.access.mapper.BidMapper;
import com.seahigh.tutorheroes.demand.model.Bid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Repository
@Slf4j
public class BidAccess {
    @Resource
    private BidMapper bidMapper;

    public Bid insertBid(Bid bid){
        bidMapper.insert(bid);
        return bid;
    }

    public Bid retrieveBidById(Long id) { return bidMapper.selectById(id); }
}
