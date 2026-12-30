package com.mall.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Cart {
    private Long id;
    private Long userId;
    private Long specId;
    private Integer num;
    private Integer checked;
    private LocalDateTime createTime;
    private Integer count;

    // 联表展示字段
    private String goodsName;
    private String specName;
    private String mainImage;
    private BigDecimal price;
    private Integer stock;
    private Long goodsId;


      
}
