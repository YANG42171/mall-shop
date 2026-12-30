package com.mall.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class GoodsSpec {
    private Long id;
    private Long goodsId;
    private String specName;
    private BigDecimal price;
    private Integer stock;
    private String skuCode;
}
