package org.example.test_fin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.test_fin.common.*;
import org.example.test_fin.entity.*;
import org.example.test_fin.mapper.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartMapper cartMapper;
    private final GoodsMapper goodsMapper;
    public CartController(CartMapper cartMapper, GoodsMapper goodsMapper) {
        this.cartMapper = cartMapper; this.goodsMapper = goodsMapper;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        List<Cart> carts = cartMapper.selectList(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, UserContext.getUserId()).orderByDesc(Cart::getId));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Cart c : carts) {
            Goods g = goodsMapper.selectById(c.getGoodsId());
            if (g != null) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", c.getId()); row.put("quantity", c.getQuantity()); row.put("goods", g);
                rows.add(row);
            }
        }
        return Result.ok(rows);
    }

    @PostMapping
    public Result<?> add(@RequestBody Cart cart) {
        Long uid = UserContext.getUserId();
        Goods goods = goodsMapper.selectById(cart.getGoodsId());
        if (goods == null) throw new BusinessException(404, "商品不存在");
        if (goods.getStatus() != Constants.GOODS_ON_SALE) throw new BusinessException("商品当前不可购买");
        if (Objects.equals(goods.getSellerId(), uid)) throw new BusinessException("不能购买自己发布的商品");
        Cart existing = cartMapper.selectOne(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, uid).eq(Cart::getGoodsId, cart.getGoodsId()).last("LIMIT 1"));
        if (existing == null) {
            cart.setUserId(uid); cart.setQuantity(1); cartMapper.insert(cart);
        }
        return Result.ok();
    }

    @PutMapping("/{id}/quantity/{quantity}")
    public Result<?> quantity(@PathVariable Long id, @PathVariable Integer quantity) {
        Cart cart = cartMapper.selectById(id);
        if (cart == null || !Objects.equals(cart.getUserId(), UserContext.getUserId())) throw new BusinessException(403, "无权操作");
        cart.setQuantity(Math.max(1, Math.min(quantity, 9))); cartMapper.updateById(cart);
        return Result.ok();
    }

    @DeleteMapping("/{goodsId}")
    public Result<?> remove(@PathVariable Long goodsId) {
        cartMapper.delete(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, UserContext.getUserId()).eq(Cart::getGoodsId, goodsId));
        return Result.ok();
    }

    @DeleteMapping
    public Result<?> clear() {
        cartMapper.delete(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, UserContext.getUserId()));
        return Result.ok();
    }
}