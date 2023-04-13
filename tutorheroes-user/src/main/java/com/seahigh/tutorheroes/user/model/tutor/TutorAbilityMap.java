package com.seahigh.tutorheroes.user.model.tutor;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author wangyonggang
 * @date 2023/4/12
 * @description tutor 和 CourseCategory 表之间的映射
 */
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper =true)
@Data
public class TutorAbilityMap extends BaseModel {
    private Long tutorId;

    private Long courseCategoryId;
}
