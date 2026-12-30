package com.mall.entity;

import lombok.Data;

@Data
public class Category {
    private Long id;
    private String name;
    private Integer sort;
    private String icon;
}
