package org.example.test_fin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.test_fin.common.*;
import org.example.test_fin.dto.OrderDTO;
import org.example.test_fin.entity.Order;
import org.example.test_fin.mapper.OrderMapper;
import org.example.test_fin.service.OrderService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final OrderMapper orderMapper;
    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService; this.orderMapper = orderMapper;
    }

    @PostMapping
    public Result<?> create(@Validated @RequestBody OrderDTO dto) { return Result.ok(orderService.create(UserContext.getUserId(), dto.getGoodsId())); }
    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Long id) { return Result.ok(orderService.get(id)); }
    @PostMapping("/{id}/pay")
    public Result<?> pay(@PathVariable Long id) { orderService.pay(id); return Result.ok(); }
    @PostMapping("/{id}/ship")
    public Result<?> ship(@PathVariable Long id) { orderService.ship(id); return Result.ok(); }
    @PostMapping("/{id}/confirm")
    public Result<?> confirm(@PathVariable Long id) { orderService.confirm(id); return Result.ok(); }
    @PostMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id) { orderService.cancel(id); return Result.ok(); }
    @PostMapping("/{id}/dispute")
    public Result<?> dispute(@PathVariable Long id) { orderService.dispute(id); return Result.ok(); }
    @GetMapping("/buyer")
    public Result<List<Order>> buyerOrders() {
        return Result.ok(orderMapper.selectList(new LambdaQueryWrapper<Order>().eq(Order::getBuyerId, UserContext.getUserId()).orderByDesc(Order::getCreateTime)));
    }
    @GetMapping("/seller")
    public Result<List<Order>> sellerOrders() {
        return Result.ok(orderMapper.selectList(new LambdaQueryWrapper<Order>().eq(Order::getSellerId, UserContext.getUserId()).orderByDesc(Order::getCreateTime)));
    }
}