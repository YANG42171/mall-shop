package com.mall.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderCreateDTO {
    @NotNull(message = "收货地址不能为空")
    private Long addressId;
    private String remark;
    /** 结算的购物车ID集合；为空时结算当前所有勾选商品 */
    private java.util.List<Long> cartIds;
}
