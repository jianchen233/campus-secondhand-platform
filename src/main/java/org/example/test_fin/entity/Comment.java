package org.example.test_fin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_comment")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long fromUser;
    private Long toUser;
    private Integer rating;
    private String content;
    private LocalDateTime createTime;
}