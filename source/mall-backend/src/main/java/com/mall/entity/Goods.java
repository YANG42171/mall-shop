package com.mall.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Goods {
    private Long id;
    private Long categoryId;
    private String goodsName;
    private String brand;
    private String subtitle;
    private String mainImage;
    private String detail;
    private Integer status;
    private Integer sales;
    private LocalDateTime createTime;

    /** 分类名称，联表查询返回 */
    private String categoryName;
    /** SKU 规格列表，详情页返回 */
    private List<GoodsSpec> specs;
}
