package org.example.test_fin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChatDTO {
    @NotNull(message = "接收人不能为空")
    private Long toUser;
    @NotNull(message = "商品不能为空")
    private Long goodsId;
    @NotBlank(message = "内容不能为空")
    private String content;
}
