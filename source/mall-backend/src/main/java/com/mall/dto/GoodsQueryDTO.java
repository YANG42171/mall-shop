package com.mall.dto;

import lombok.Data;

@Data
public class GoodsQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 8;
    private String name;
    private Long categoryId;
    private String brand;
    private Integer status;
}
