package com.seahigh.tutorheroes.demand.service;

import com.seahigh.tutorheroes.demand.access.BidAccess;
import com.seahigh.tutorheroes.demand.model.Bid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class BidService {
    @Resource
    private BidAccess bidAccess;

    public void createBid(Bid bid){
        bidAccess.insertBid(bid);
    }

    public Bid getBidById(Long bidId) { return bidAccess.retrieveBidById(bidId); }
}
