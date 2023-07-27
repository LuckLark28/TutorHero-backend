package com.seahigh.tutorheroes.remote.service.feign;

import com.seahigh.tutorheroes.common.response.ServerResponseEntity;
import com.seahigh.tutorheroes.remote.service.DTO.ServiceRateStatisticsDTO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceGoodsBasicInfoVO;
import com.seahigh.tutorheroes.remote.service.VO.ServiceRateVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

import static com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX;

/**
 * @author wangyonggang
 * @date 2023/5/17
 * @description
 */
@FeignClient(value="tutorheroes-service", contextId = "service")
public interface ServiceGoodsFeignClient {
    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/service/basic-info")
    ServerResponseEntity<ServiceGoodsBasicInfoVO> getServiceBasicInfo(@RequestParam(value = "id") Long id, @RequestParam(value = "includingCourseCategory") boolean includingCourseCategory, @RequestParam(value = "includingTutor") boolean includingTutor, @RequestParam(value = "includingRate") boolean includingRate);

    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/service/basic-infos")
    ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceBasicInfos(@RequestParam(value = "ids") List<Long> ids, @RequestParam(value = "includingCourseCategory") boolean includingCourseCategory, @RequestParam(value = "includingTutor") boolean includingTutor, @RequestParam(value = "includingRate") boolean includingRate);

    @PutMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/service/update-statistics")
    ServerResponseEntity<String> updateServiceStatistics(@Valid @RequestBody ServiceRateStatisticsDTO serviceRateStatisticsDTO);

    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/service/get-service-statistics")
    ServerResponseEntity<List<ServiceRateVO>> getServiceStatisticsByTutorId(@RequestParam(value = "tutorId") Long tutorId);

    @PutMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/service/pause-service")
    ServerResponseEntity<String> pauseServiceGoods(@RequestParam(value = "tutorId") Long tutorId, @RequestParam(value = "courseCategoryIds") List<Long> courseCategoryIds);

    @GetMapping(value = FEIGN_INSIDE_URL_PREFIX + "/insider/service/by-businessType-and-courseCategory")
    ServerResponseEntity<List<ServiceGoodsBasicInfoVO>> getServiceGoodsByBusinessTypeAndCourseCategory(@RequestParam(value = "businessType") Integer businessType, @RequestParam(value = "courseCategoryId") Long courseCategoryId);
}
