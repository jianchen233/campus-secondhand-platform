package org.example.test_fin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.test_fin.common.*;
import org.example.test_fin.entity.*;
import org.example.test_fin.mapper.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final FavoriteMapper favoriteMapper;
    private final GoodsMapper goodsMapper;
    public FavoriteController(FavoriteMapper favoriteMapper, GoodsMapper goodsMapper) {
        this.favoriteMapper = favoriteMapper; this.goodsMapper = goodsMapper;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        Long uid = UserContext.getUserId();
        List<Favorite> favorites = favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, uid).orderByDesc(Favorite::getCreateTime));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Favorite f : favorites) {
            Goods g = goodsMapper.selectById(f.getGoodsId());
            if (g != null && g.getStatus() != Constants.GOODS_VIOLATION) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("favoriteId", f.getId()); row.put("goods", g); row.put("createTime", f.getCreateTime());
                rows.add(row);
            }
        }
        return Result.ok(rows);
    }

    @GetMapping("/{goodsId}/check")
    public Result<Boolean> check(@PathVariable Long goodsId) {
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, UserContext.getUserId()).eq(Favorite::getGoodsId, goodsId));
        return Result.ok(count > 0);
    }

    @PostMapping("/{goodsId}")
    public Result<Boolean> add(@PathVariable Long goodsId) {
        if (goodsMapper.selectById(goodsId) == null) throw new BusinessException(404, "商品不存在");
        Long uid = UserContext.getUserId();
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, uid).eq(Favorite::getGoodsId, goodsId));
        if (count == 0) {
            Favorite f = new Favorite(); f.setUserId(uid); f.setGoodsId(goodsId); f.setCreateTime(LocalDateTime.now());
            favoriteMapper.insert(f);
        }
        return Result.ok(true);
    }

    @DeleteMapping("/{goodsId}")
    public Result<Boolean> remove(@PathVariable Long goodsId) {
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, UserContext.getUserId()).eq(Favorite::getGoodsId, goodsId));
        return Result.ok(false);
    }
}