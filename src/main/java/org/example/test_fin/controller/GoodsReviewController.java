package org.example.test_fin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.test_fin.common.*;
import org.example.test_fin.entity.*;
import org.example.test_fin.mapper.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/goods/{goodsId}/reviews")
public class GoodsReviewController {
    private final GoodsReviewMapper reviewMapper;
    private final GoodsMapper goodsMapper;
    private final UserMapper userMapper;

    public GoodsReviewController(GoodsReviewMapper reviewMapper, GoodsMapper goodsMapper, UserMapper userMapper) {
        this.reviewMapper = reviewMapper; this.goodsMapper = goodsMapper; this.userMapper = userMapper;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list(@PathVariable Long goodsId) {
        List<GoodsReview> reviews = reviewMapper.selectList(new LambdaQueryWrapper<GoodsReview>()
                .eq(GoodsReview::getGoodsId, goodsId).orderByDesc(GoodsReview::getCreateTime));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (GoodsReview review : reviews) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", review.getId()); row.put("goodsId", review.getGoodsId());
            row.put("userId", review.getUserId()); row.put("rating", review.getRating());
            row.put("content", review.getContent()); row.put("createTime", review.getCreateTime());
            User user = userMapper.selectById(review.getUserId());
            Map<String, Object> author = new LinkedHashMap<>();
            author.put("id", review.getUserId());
            author.put("username", user == null ? "buyer" : user.getUsername());
            author.put("nickname", user == null ? "买家" : (user.getNickname() == null ? user.getUsername() : user.getNickname()));
            author.put("avatar", user == null ? null : user.getAvatar());
            row.put("user", author); rows.add(row);
        }
        return Result.ok(rows);
    }

    @PostMapping
    public Result<Map<String, Object>> save(@PathVariable Long goodsId, @RequestBody Map<String, Object> body) {
        if (!Constants.ROLE_BUYER.equals(UserContext.getRole())) throw new BusinessException(403, "只有买家账号可以评价留言");
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) throw new BusinessException(404, "商品不存在");
        Long uid = UserContext.getUserId();
        if (Objects.equals(goods.getSellerId(), uid)) throw new BusinessException("不能评价自己发布的商品");
        int rating = body.get("rating") == null ? 5 : Integer.parseInt(body.get("rating").toString());
        if (rating < 1 || rating > 5) throw new BusinessException(400, "评分应为1-5星");
        String content = body.get("content") == null ? "" : body.get("content").toString().trim();
        if (content.isEmpty()) throw new BusinessException(400, "请输入评价留言内容");
        if (content.length() > 500) throw new BusinessException(400, "评价留言最多500字");

        GoodsReview review = reviewMapper.selectOne(new LambdaQueryWrapper<GoodsReview>()
                .eq(GoodsReview::getGoodsId, goodsId).eq(GoodsReview::getUserId, uid).last("LIMIT 1"));
        if (review == null) {
            review = new GoodsReview(); review.setGoodsId(goodsId); review.setUserId(uid); review.setCreateTime(LocalDateTime.now());
        }
        review.setRating(rating); review.setContent(content); review.setCreateTime(LocalDateTime.now());
        if (review.getId() == null) reviewMapper.insert(review); else reviewMapper.updateById(review);
        return Result.ok(Map.of("id", review.getId(), "rating", rating, "content", content));
    }
}