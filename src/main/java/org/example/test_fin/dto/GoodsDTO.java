package org.example.test_fin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class GoodsDTO {
    private Long id;
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    @NotBlank(message = "标题不能为空")
    private String title;
    @NotNull(message = "价格不能为空")
    private BigDecimal price;
    private String conditionLevel;
    private String images;
    private String description;
}
