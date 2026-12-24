package org.example.test_fin.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderDTO {
    @NotNull(message = "商品不能为空")
    private Long goodsId;
}
