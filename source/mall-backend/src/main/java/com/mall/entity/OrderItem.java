package com.mall.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderItem {
    private Long id;
    private Long orderId;
    private Long goodsId;
    private Long specId;
    private String goodsName;
    private String specName;
    private String mainImage;
    private BigDecimal price;
    private Integer num;
}
