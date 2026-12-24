package org.example.test_fin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.example.test_fin.common.*;
import org.example.test_fin.dto.ChatDTO;
import org.example.test_fin.entity.*;
import org.example.test_fin.mapper.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatMapper chatMapper;
    private final GoodsMapper goodsMapper;
    private final UserMapper userMapper;
    public ChatController(ChatMapper chatMapper, GoodsMapper goodsMapper, UserMapper userMapper) {
        this.chatMapper = chatMapper; this.goodsMapper = goodsMapper; this.userMapper = userMapper;
    }

    @GetMapping("/goods/{goodsId}")
    public Result<List<Chat>> list(@PathVariable Long goodsId) {
        Long uid = UserContext.getUserId();
        List<Chat> rows = chatMapper.selectList(new LambdaQueryWrapper<Chat>()
                .eq(Chat::getGoodsId, goodsId)
                .and(w -> w.eq(Chat::getFromUser, uid).or().eq(Chat::getToUser, uid))
                .orderByAsc(Chat::getCreateTime));
        markRead(goodsId, uid);
        return Result.ok(rows);
    }

    @PostMapping
    public Result<Chat> send(@Validated @RequestBody ChatDTO dto) {
        if (dto.getContent() == null || dto.getContent().isBlank() || dto.getContent().length() > 500)
            throw new BusinessException(400, "留言内容应为1-500字");
        Goods goods = goodsMapper.selectById(dto.getGoodsId());
        if (goods == null) throw new BusinessException(404, "商品不存在");
        Long uid = UserContext.getUserId();
        Long target = dto.getToUser() == null ? goods.getSellerId() : dto.getToUser();
        if (target.equals(uid)) throw new BusinessException("不能给自己留言");
        if (!target.equals(goods.getSellerId())) throw new BusinessException("只能联系商品卖家");
        Chat chat = new Chat(); chat.setFromUser(uid); chat.setToUser(target); chat.setGoodsId(goods.getId());
        chat.setContent(dto.getContent().trim()); chat.setIsRead(0); chat.setCreateTime(LocalDateTime.now());
        chatMapper.insert(chat);
        return Result.ok(chat);
    }

    @GetMapping("/conversations")
    public Result<List<Map<String, Object>>> conversations() {
        Long uid = UserContext.getUserId();
        List<Chat> all = chatMapper.selectList(new LambdaQueryWrapper<Chat>()
                .and(w -> w.eq(Chat::getFromUser, uid).or().eq(Chat::getToUser, uid))
                .orderByDesc(Chat::getCreateTime));
        Map<String, Map<String, Object>> grouped = new LinkedHashMap<>();
        for (Chat c : all) {
            Long otherId = Objects.equals(c.getFromUser(), uid) ? c.getToUser() : c.getFromUser();
            String key = c.getGoodsId() + "-" + otherId;
            Map<String, Object> row = grouped.get(key);
            if (row == null) {
                row = new LinkedHashMap<>();
                row.put("goodsId", c.getGoodsId());
                Goods goods = goodsMapper.selectById(c.getGoodsId());
                row.put("goodsTitle", goods == null ? "商品已删除" : goods.getTitle());
                row.put("goodsImages", goods == null ? "" : goods.getImages());
                row.put("otherUserId", otherId);
                User other = userMapper.selectById(otherId);
                row.put("otherUsername", other == null ? "用户" + otherId : other.getUsername());
                row.put("otherNickname", other == null ? "用户" + otherId : other.getNickname());
                row.put("lastContent", c.getContent());
                row.put("lastTime", c.getCreateTime());
                row.put("unreadCount", 0);
                grouped.put(key, row);
            }
            if (Objects.equals(c.getToUser(), uid) && Integer.valueOf(0).equals(c.getIsRead())) {
                row.put("unreadCount", ((Number) row.get("unreadCount")).intValue() + 1);
            }
        }
        return Result.ok(new ArrayList<>(grouped.values()));
    }

    @PostMapping("/read/{goodsId}")
    public Result<?> read(@PathVariable Long goodsId) {
        markRead(goodsId, UserContext.getUserId());
        return Result.ok();
    }

    private void markRead(Long goodsId, Long uid) {
        Chat update = new Chat(); update.setIsRead(1); update.setReadTime(LocalDateTime.now());
        chatMapper.update(update, new LambdaUpdateWrapper<Chat>()
                .eq(Chat::getGoodsId, goodsId).eq(Chat::getToUser, uid).eq(Chat::getIsRead, 0));
    }
}