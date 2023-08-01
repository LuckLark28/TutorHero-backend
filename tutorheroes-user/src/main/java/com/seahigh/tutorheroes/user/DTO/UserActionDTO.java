package com.seahigh.tutorheroes.user.DTO;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wangyonggang
 * @date 2023/8/1
 * @description
 */
@Data
public class UserActionDTO {

        private Long userId;

        @NotNull(message = "访问路径不能为空")
        private String path;

}
