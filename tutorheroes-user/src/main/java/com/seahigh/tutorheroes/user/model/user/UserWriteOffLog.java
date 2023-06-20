package com.seahigh.tutorheroes.user.model.user;

import com.seahigh.tutorheroes.common.database.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class UserWriteOffLog extends BaseModel {

    private String leaveReasonSelect;

    private String leaveReason;
}
