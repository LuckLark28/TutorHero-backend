package com.seahigh.tutorheroes.remote.business.DTO;

import lombok.Data;

/**
 * @author wangyonggang
 * @date 2023/6/9
 * @description
 */
@Data
public class SmsDTO {
    private String phoneNumber;
    private String code;
}
