package com.mall.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class GoodsSaveDTO {
    private Long id;
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    @NotBlank(message = "商品名称不能为空")
    private String goodsName;
    private String brand;
    private String subtitle;
    private String mainImage;
    private String detail;
    private Integer status = 1;
    /** 首个SKU价格/库存，后台表单简化录入；同时支持多规格 */
    private BigDecimal price;
    private Integer stock;
    private List<SpecDTO> specs;

    @Data
    public static class SpecDTO {
        private Long id;
        private String specName;
        private BigDecimal price;
        private Integer stock;
        private String skuCode;
    }
}
