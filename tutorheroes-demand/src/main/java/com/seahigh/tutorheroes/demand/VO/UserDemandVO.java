package com.seahigh.tutorheroes.demand.VO;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserDemandVO extends DemandVO{
    List<BidBasicVO> bids;
}
