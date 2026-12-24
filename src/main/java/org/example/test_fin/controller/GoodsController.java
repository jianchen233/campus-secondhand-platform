package org.example.test_fin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.test_fin.common.*;
import org.example.test_fin.dto.GoodsDTO;
import org.example.test_fin.entity.Goods;
import org.example.test_fin.mapper.GoodsMapper;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/goods")
public class GoodsController {
    private final GoodsMapper goodsMapper;
    public GoodsController(GoodsMapper goodsMapper) { this.goodsMapper = goodsMapper; }

    @GetMapping("/list")
    public Result<Page<Goods>> list(@RequestParam(defaultValue = "1") long page,
                                    @RequestParam(defaultValue = "12") long size,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Long categoryId,
                                    @RequestParam(defaultValue = "new") String sort) {
        LambdaQueryWrapper<Goods> q = new LambdaQueryWrapper<>();
        q.eq(Goods::getStatus, Constants.GOODS_ON_SALE);
        if (categoryId != null) q.eq(Goods::getCategoryId, categoryId);
        if (keyword != null && !keyword.isBlank()) {
            q.and(w -> w.like(Goods::getTitle, keyword.trim()).or().like(Goods::getDescription, keyword.trim()));
        }
        if ("priceAsc".equals(sort)) q.orderByAsc(Goods::getPrice);
        else if ("priceDesc".equals(sort)) q.orderByDesc(Goods::getPrice);
        else q.orderByDesc(Goods::getCreateTime);
        return Result.ok(goodsMapper.selectPage(new Page<>(Math.max(1, page), Math.min(50, Math.max(1, size))), q));
    }

    @GetMapping("/{id}")
    public Result<Goods> detail(@PathVariable Long id) {
        Goods goods = goodsMapper.selectById(id);
        if (goods == null || goods.getStatus() == Constants.GOODS_VIOLATION) throw new BusinessException(404, "商品不存在");
        return Result.ok(goods);
    }

    @GetMapping("/my")
    public Result<List<Goods>> myGoods() {
        return Result.ok(goodsMapper.selectList(new LambdaQueryWrapper<Goods>()
                .eq(Goods::getSellerId, UserContext.getUserId()).orderByDesc(Goods::getCreateTime)));
    }

    @PostMapping
    public Result<Goods> add(@Validated @RequestBody GoodsDTO dto) {
        Long uid = UserContext.getUserId();
        if (!Constants.ROLE_SELLER.equals(UserContext.getRole()) && !UserContext.isAdmin())
            throw new BusinessException(403, "只有卖家账号可以发布商品");
        validate(dto);
        Goods goods = new Goods();
        copy(dto, goods); goods.setSellerId(uid); goods.setStatus(Constants.GOODS_PENDING);
        goods.setCreateTime(LocalDateTime.now()); goodsMapper.insert(goods);
        return Result.ok(goods);
    }

    @PutMapping("/{id}")
    public Result<Goods> update(@PathVariable Long id, @Validated @RequestBody GoodsDTO dto) {
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) throw new BusinessException(404, "商品不存在");
        if (!Objects.equals(goods.getSellerId(), UserContext.getUserId()) && !UserContext.isAdmin())
            throw new BusinessException(403, "无权修改该商品");
        validate(dto); copy(dto, goods);
        if (!UserContext.isAdmin()) goods.setStatus(Constants.GOODS_PENDING);
        goodsMapper.updateById(goods);
        return Result.ok(goods);
    }

    @PutMapping("/{id}/status/{status}")
    public Result<?> changeStatus(@PathVariable Long id, @PathVariable Integer status) {
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) throw new BusinessException(404, "商品不存在");
        if (!UserContext.isAdmin()) {
            if (!Objects.equals(goods.getSellerId(), UserContext.getUserId())) throw new BusinessException(403, "无权操作该商品");
            if (status != Constants.GOODS_ON_SALE && status != Constants.GOODS_OFF) throw new BusinessException(403, "卖家只能上架或下架已审核商品");
            if (goods.getStatus() == Constants.GOODS_PENDING) throw new BusinessException("商品尚未通过审核");
        }
        goods.setStatus(status); goodsMapper.updateById(goods);
        return Result.ok();
    }

    private void validate(GoodsDTO dto) {
        if (dto.getCategoryId() == null) throw new BusinessException(400, "请选择分类");
        if (dto.getTitle() == null || dto.getTitle().isBlank()) throw new BusinessException(400, "请输入标题");
        if (dto.getPrice() == null || dto.getPrice().signum() < 0) throw new BusinessException(400, "价格不正确");
        if (dto.getDescription() == null || dto.getDescription().isBlank()) throw new BusinessException(400, "请输入商品描述");
    }
    private void copy(GoodsDTO dto, Goods goods) {
        goods.setCategoryId(dto.getCategoryId()); goods.setTitle(dto.getTitle().trim()); goods.setPrice(dto.getPrice());
        goods.setConditionLevel(dto.getConditionLevel()); goods.setImages(dto.getImages()); goods.setDescription(dto.getDescription().trim());
    }
}