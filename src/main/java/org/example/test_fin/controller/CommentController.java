package org.example.test_fin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.test_fin.common.*;
import org.example.test_fin.entity.*;
import org.example.test_fin.mapper.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    private final CommentMapper commentMapper;
    private final OrderMapper orderMapper;
    public CommentController(CommentMapper commentMapper, OrderMapper orderMapper) {
        this.commentMapper = commentMapper; this.orderMapper = orderMapper;
    }

    @PostMapping
    public Result<?> add(@RequestBody Comment comment) {
        if (comment.getOrderId() == null) throw new BusinessException(400, "订单不能为空");
        Order order = orderMapper.selectById(comment.getOrderId());
        if (order == null) throw new BusinessException(404, "订单不存在");
        if (!Objects.equals(order.getBuyerId(), UserContext.getUserId())) throw new BusinessException(403, "只有买家可以评价订单");
        if (order.getStatus() != Constants.ORDER_FINISHED) throw new BusinessException("订单完成后才能评价");
        if (commentMapper.selectCount(new LambdaQueryWrapper<Comment>().eq(Comment::getOrderId, order.getId())) > 0)
            throw new BusinessException("该订单已经评价");
        int rating = comment.getRating() == null ? 5 : comment.getRating();
        if (rating < 1 || rating > 5) throw new BusinessException(400, "评分应为1-5星");
        if (comment.getContent() != null && comment.getContent().length() > 500) throw new BusinessException(400, "评价最多500字");
        comment.setFromUser(order.getBuyerId()); comment.setToUser(order.getSellerId());
        comment.setRating(rating); comment.setCreateTime(LocalDateTime.now()); commentMapper.insert(comment);
        return Result.ok();
    }

    @GetMapping("/user/{userId}")
    public Result<List<Comment>> listByUser(@PathVariable Long userId) {
        return Result.ok(commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getToUser, userId).orderByDesc(Comment::getCreateTime)));
    }
}