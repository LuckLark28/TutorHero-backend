package com.seahigh.tutorheroes.activity.strategy;

import com.seahigh.tutorheroes.activity.DTO.ActivityDTO;
import com.seahigh.tutorheroes.activity.model.Activity;

/**
 * @author wangyonggang
 * @date 2023/7/2
 * @description
 */
public interface ActivityStrategy {
    String doActivity(ActivityDTO activityDTO);
}
