package com.mall.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class CartDTO {
    @NotNull(message = "规格ID不能为空")
    private Long specId;
    @Min(value = 1, message = "数量至少为1")
    private Integer num = 1;
    private Integer checked = 1;
}
