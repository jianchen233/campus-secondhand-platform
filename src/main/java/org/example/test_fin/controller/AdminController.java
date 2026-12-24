package org.example.test_fin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.test_fin.common.*;
import org.example.test_fin.entity.*;
import org.example.test_fin.mapper.*;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserMapper userMapper;
    private final GoodsMapper goodsMapper;
    private final CategoryMapper categoryMapper;
    private final OrderMapper orderMapper;
    private final CommentMapper commentMapper;
    private final AnnouncementMapper announcementMapper;
    private final StatsMapper statsMapper;

    public AdminController(UserMapper userMapper, GoodsMapper goodsMapper, CategoryMapper categoryMapper,
                           OrderMapper orderMapper, CommentMapper commentMapper, AnnouncementMapper announcementMapper, StatsMapper statsMapper) {
        this.userMapper = userMapper; this.goodsMapper = goodsMapper; this.categoryMapper = categoryMapper;
        this.orderMapper = orderMapper; this.commentMapper = commentMapper; this.announcementMapper = announcementMapper; this.statsMapper = statsMapper;
    }

    private void admin() { if (!UserContext.isAdmin()) throw new BusinessException(403, "仅管理员可操作"); }

    @GetMapping("/users")
    public Result<List<User>> users() {
        admin(); List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>().orderByDesc(User::getCreateTime));
        users.forEach(u -> u.setPassword(null)); return Result.ok(users);
    }
    @PutMapping("/users/{id}/status/{status}")
    public Result<?> userStatus(@PathVariable Long id, @PathVariable Integer status) {
        admin(); if (!List.of(0, 1, 2).contains(status)) throw new BusinessException(400, "用户状态不正确");
        User u = userMapper.selectById(id); if (u == null) throw new BusinessException(404, "用户不存在");
        if (Objects.equals(id, UserContext.getUserId()) && status != 1) throw new BusinessException("不能封禁当前管理员账号");
        u.setStatus(status); userMapper.updateById(u); return Result.ok();
    }

    @GetMapping("/goods")
    public Result<List<Goods>> goods(@RequestParam(required = false) Integer status) {
        admin(); LambdaQueryWrapper<Goods> q = new LambdaQueryWrapper<>();
        if (status != null) q.eq(Goods::getStatus, status); q.orderByDesc(Goods::getCreateTime); return Result.ok(goodsMapper.selectList(q));
    }
    @PutMapping("/goods/{id}/status/{status}")
    public Result<?> goodsStatus(@PathVariable Long id, @PathVariable Integer status) {
        admin(); if (status < 0 || status > 5) throw new BusinessException(400, "商品状态不正确");
        Goods g = goodsMapper.selectById(id); if (g == null) throw new BusinessException(404, "商品不存在");
        g.setStatus(status); goodsMapper.updateById(g); return Result.ok();
    }

    @PostMapping("/categories")
    public Result<Category> addCategory(@RequestBody Category category) {
        admin(); if (category.getName() == null || category.getName().isBlank()) throw new BusinessException(400, "分类名不能为空");
        category.setId(null); category.setParentId(category.getParentId() == null ? 0L : category.getParentId());
        category.setSort(category.getSort() == null ? 0 : category.getSort()); categoryMapper.insert(category); return Result.ok(category);
    }
    @PutMapping("/categories/{id}")
    public Result<Category> updateCategory(@PathVariable Long id, @RequestBody Category body) {
        admin(); Category c = categoryMapper.selectById(id); if (c == null) throw new BusinessException(404, "分类不存在");
        c.setName(body.getName()); c.setParentId(body.getParentId()); c.setSort(body.getSort()); categoryMapper.updateById(c); return Result.ok(c);
    }
    @DeleteMapping("/categories/{id}")
    public Result<?> deleteCategory(@PathVariable Long id) {
        admin(); if (goodsMapper.selectCount(new LambdaQueryWrapper<Goods>().eq(Goods::getCategoryId, id)) > 0)
            throw new BusinessException("该分类下已有商品，不能删除");
        categoryMapper.deleteById(id); return Result.ok();
    }

    @GetMapping("/orders")
    public Result<List<Order>> orders() { admin(); return Result.ok(orderMapper.selectList(new LambdaQueryWrapper<Order>().orderByDesc(Order::getCreateTime))); }
    @PutMapping("/orders/{id}/status/{status}")
    public Result<?> orderStatus(@PathVariable Long id, @PathVariable Integer status) {
        admin(); if (status != Constants.ORDER_FINISHED && status != Constants.ORDER_CANCELLED)
            throw new BusinessException(400, "管理员只能结案或取消纠纷订单");
        Order o = orderMapper.selectById(id); if (o == null) throw new BusinessException(404, "订单不存在");
        o.setStatus(status); orderMapper.updateById(o);
        Goods g = goodsMapper.selectById(o.getGoodsId());
        if (g != null) { g.setStatus(status == Constants.ORDER_FINISHED ? Constants.GOODS_SOLD : Constants.GOODS_ON_SALE); goodsMapper.updateById(g); }
        return Result.ok();
    }

    @GetMapping("/comments")
    public Result<List<Comment>> comments() { admin(); return Result.ok(commentMapper.selectList(new LambdaQueryWrapper<Comment>().orderByDesc(Comment::getCreateTime))); }
    @DeleteMapping("/comments/{id}")
    public Result<?> deleteComment(@PathVariable Long id) { admin(); commentMapper.deleteById(id); return Result.ok(); }

    @GetMapping("/announcements")
    public Result<List<Announcement>> announcements() { admin(); return Result.ok(announcementMapper.selectList(new LambdaQueryWrapper<Announcement>().orderByDesc(Announcement::getCreateTime))); }
    @PostMapping("/announcements")
    public Result<Announcement> addAnnouncement(@RequestBody Announcement body) {
        admin(); if (body.getTitle() == null || body.getTitle().isBlank() || body.getContent() == null || body.getContent().isBlank())
            throw new BusinessException(400, "标题和内容不能为空");
        body.setId(null); body.setPublisherId(UserContext.getUserId()); body.setStatus(1); body.setCreateTime(LocalDateTime.now());
        announcementMapper.insert(body); return Result.ok(body);
    }
    @DeleteMapping("/announcements/{id}")
    public Result<?> deleteAnnouncement(@PathVariable Long id) { admin(); announcementMapper.deleteById(id); return Result.ok(); }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        admin();
        List<Order> orders = orderMapper.selectList(null);
        BigDecimal turnover = orders.stream().filter(o -> o.getStatus() == Constants.ORDER_FINISHED)
                .map(Order::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("users", userMapper.selectCount(null)); data.put("goods", goodsMapper.selectCount(null));
        data.put("orders", orders.size()); data.put("turnover", turnover);
        data.put("pendingGoods", goodsMapper.selectCount(new LambdaQueryWrapper<Goods>().eq(Goods::getStatus, 0)));
        data.put("disputes", orders.stream().filter(o -> o.getStatus() == Constants.ORDER_DISPUTE).count());
        return Result.ok(data);
    }

    @GetMapping("/trends")
    public Result<List<Map<String, Object>>> trends(@RequestParam(defaultValue = "7") Integer days) {
        admin();
        int safeDays = Math.max(1, Math.min(days == null ? 7 : days, 30));
        return Result.ok(statsMapper.selectAdminTrends(safeDays));
    }
}