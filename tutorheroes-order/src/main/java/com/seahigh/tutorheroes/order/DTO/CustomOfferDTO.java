package com.seahigh.tutorheroes.order.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author wangyonggang
 * @date 2023/5/7
 * @description
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomOfferDTO {
    private Long id;

    @NotNull(message = "serviceGoodsId不能为空")
    private Long serviceGoodsId;

    @NotNull(message = "targetUserId不能为空")
    private Long targetUserId;

    private Long demandId;

    @NotNull(message = "timeToDeliver不能为空")
    private Long timeToDeliver;

    @NotNull(message = "price不能为空")
    @DecimalMin(value = "100.00")
    private BigDecimal price;

    @NotNull(message = "description不能为空")
    private String description;

    @NotNull(message = "businessType不能为空")
    private String businessType;

    @NotNull(message = "extraFields不能为空")
    private List<CustomOfferExtraFieldsDTO> extraFields;

}
