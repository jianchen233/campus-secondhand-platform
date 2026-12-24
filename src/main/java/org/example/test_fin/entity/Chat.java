package org.example.test_fin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_chat")
public class Chat {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long fromUser;
    private Long toUser;
    private Long goodsId;
    private String content;
    private Integer isRead;
    private LocalDateTime readTime;
    private LocalDateTime createTime;
}