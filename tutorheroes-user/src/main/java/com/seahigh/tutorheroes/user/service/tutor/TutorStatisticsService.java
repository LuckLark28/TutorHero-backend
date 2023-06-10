package com.seahigh.tutorheroes.user.service.tutor;

import cn.hutool.core.util.NumberUtil;
import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.service.VO.ServiceRateVO;
import com.seahigh.tutorheroes.remote.service.feign.ServiceGoodsFeignClient;
import com.seahigh.tutorheroes.user.VO.tutor.TutorPublicStatisticsVO;
import com.seahigh.tutorheroes.user.access.tutor.TutorStatisticsAccess;
import com.seahigh.tutorheroes.user.constants.TutorLevelEnum;
import com.seahigh.tutorheroes.user.model.tutor.TutorStatistics;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/6/6
 * @description
 */
@Service
public class TutorStatisticsService {
    @Resource
    private TutorStatisticsAccess tutorStatisticsAccess;

    @Resource
    private ServiceGoodsFeignClient serviceGoodsFeignClient;

    public ServerResponseEntity<TutorPublicStatisticsVO> getTutorStatistics(Long tutorId) {
        TutorStatistics tutorStatistics = tutorStatisticsAccess.retrieveTutorStatistics(tutorId);
        if (tutorStatistics == null) {
            return ServerResponseEntity.showFailMsg("该用户不存在");
        }

        // 订单交付率
        TutorPublicStatisticsVO tutorPublicStatisticsVO = new TutorPublicStatisticsVO();
        tutorPublicStatisticsVO.setId(String.valueOf(tutorId));
        tutorPublicStatisticsVO.setLevel(TutorLevelEnum.getLevelByValue(tutorStatistics.getLevel()));
        long totalOrderCount = tutorStatistics.getDeliverOnTimeCount() + tutorStatistics.getDeliverDelayCount();
        tutorPublicStatisticsVO.setRateCount(totalOrderCount);
        if (totalOrderCount > 0) {
            tutorPublicStatisticsVO.setDeliverOnTimeRate((int) (tutorStatistics.getDeliverOnTimeCount() * 100 / totalOrderCount));
        }

        // 评分
        List<ServiceRateVO> serviceStatisticsByTutorId = serviceGoodsFeignClient.getServiceStatisticsByTutorId(tutorId);
        if (serviceStatisticsByTutorId == null || serviceStatisticsByTutorId.size() == 0) {
            return ServerResponseEntity.success(tutorPublicStatisticsVO);
        }
        Long totalRateScore = 0L;
        Long totalRateCount = 0L;
        for (ServiceRateVO serviceRateVO : serviceStatisticsByTutorId) {
            totalRateScore += serviceRateVO.getTotalRateScore();
            totalRateCount += serviceRateVO.getTotalRateCount();
        }
        tutorPublicStatisticsVO.setRateCount(totalRateCount);
        if (totalRateCount == 0) {
            return ServerResponseEntity.success(tutorPublicStatisticsVO);
        }
        tutorPublicStatisticsVO.setAverageRate(String.format("%.1f", (float)totalRateScore / totalRateCount));

        return ServerResponseEntity.success(tutorPublicStatisticsVO);
    }
}
