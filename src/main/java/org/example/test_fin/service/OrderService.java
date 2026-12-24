package org.example.test_fin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.test_fin.common.*;
import org.example.test_fin.entity.*;
import org.example.test_fin.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class OrderService {
    private final OrderMapper orderMapper;
    private final GoodsMapper goodsMapper;
    public OrderService(OrderMapper orderMapper, GoodsMapper goodsMapper) {
        this.orderMapper = orderMapper; this.goodsMapper = goodsMapper;
    }

    @Transactional
    public Order create(Long buyerId, Long goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) throw new BusinessException(404, "商品不存在");
        if (goods.getStatus() != Constants.GOODS_ON_SALE) throw new BusinessException("商品已下架或已被预订");
        if (Objects.equals(goods.getSellerId(), buyerId)) throw new BusinessException("不能购买自己发布的商品");
        Long active = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getGoodsId, goodsId).in(Order::getStatus, 0, 1, 2, 5));
        if (active > 0) throw new BusinessException("该商品已有进行中的订单");
        Order order = new Order();
        order.setOrderNo("SH" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", new Random().nextInt(1000)));
        order.setBuyerId(buyerId); order.setSellerId(goods.getSellerId()); order.setGoodsId(goodsId);
        order.setAmount(goods.getPrice()); order.setStatus(Constants.ORDER_UNPAID); order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);
        goods.setStatus(Constants.GOODS_RESERVED); goodsMapper.updateById(goods);
        return order;
    }

    public Order get(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) throw new BusinessException(404, "订单不存在");
        Long uid = UserContext.getUserId();
        if (!Objects.equals(uid, order.getBuyerId()) && !Objects.equals(uid, order.getSellerId()) && !UserContext.isAdmin())
            throw new BusinessException(403, "无权查看该订单");
        return order;
    }

    @Transactional
    public void pay(Long id) {
        Order o = owned(id, false);
        requireStatus(o, Constants.ORDER_UNPAID);
        o.setStatus(Constants.ORDER_UNSHIPPED); orderMapper.updateById(o);
    }

    @Transactional
    public void ship(Long id) {
        Order o = owned(id, true);
        requireStatus(o, Constants.ORDER_UNSHIPPED);
        o.setStatus(Constants.ORDER_UNRECEIVED); orderMapper.updateById(o);
    }

    @Transactional
    public void confirm(Long id) {
        Order o = owned(id, false);
        requireStatus(o, Constants.ORDER_UNRECEIVED);
        o.setStatus(Constants.ORDER_FINISHED); orderMapper.updateById(o);
        Goods g = goodsMapper.selectById(o.getGoodsId());
        if (g != null) { g.setStatus(Constants.GOODS_SOLD); goodsMapper.updateById(g); }
    }

    @Transactional
    public void cancel(Long id) {
        Order o = get(id);
        if (o.getStatus() != Constants.ORDER_UNPAID && o.getStatus() != Constants.ORDER_UNSHIPPED)
            throw new BusinessException("当前订单状态不能取消");
        o.setStatus(Constants.ORDER_CANCELLED); orderMapper.updateById(o);
        releaseGoods(o.getGoodsId());
    }

    @Transactional
    public void dispute(Long id) {
        Order o = owned(id, false);
        if (o.getStatus() != Constants.ORDER_UNSHIPPED && o.getStatus() != Constants.ORDER_UNRECEIVED)
            throw new BusinessException("当前订单状态不能申请纠纷");
        o.setStatus(Constants.ORDER_DISPUTE); orderMapper.updateById(o);
    }

    private Order owned(Long id, boolean seller) {
        Order o = orderMapper.selectById(id);
        if (o == null) throw new BusinessException(404, "订单不存在");
        Long expected = seller ? o.getSellerId() : o.getBuyerId();
        if (!Objects.equals(expected, UserContext.getUserId())) throw new BusinessException(403, "无权操作该订单");
        return o;
    }
    private void requireStatus(Order o, int status) {
        if (o.getStatus() != status) throw new BusinessException("订单状态不允许此操作");
    }
    private void releaseGoods(Long goodsId) {
        Goods g = goodsMapper.selectById(goodsId);
        if (g != null && g.getStatus() == Constants.GOODS_RESERVED) { g.setStatus(Constants.GOODS_ON_SALE); goodsMapper.updateById(g); }
    }
}