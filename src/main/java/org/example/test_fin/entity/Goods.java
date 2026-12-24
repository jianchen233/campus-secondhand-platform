package org.example.test_fin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_goods")
public class Goods {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sellerId;
    private Long categoryId;
    private String title;
    private BigDecimal price;
    private String conditionLevel;
    private String images;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
}