package org.example.test_fin.controller;

import org.example.test_fin.common.*;
import org.example.test_fin.entity.User;
import org.example.test_fin.mapper.*;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserMapper userMapper;
    private final StatsMapper statsMapper;
    public UserController(UserMapper userMapper, StatsMapper statsMapper) {
        this.userMapper = userMapper; this.statsMapper = statsMapper;
    }

    @GetMapping("/{id}/profile")
    public Result<Map<String, Object>> profile(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException(404, "用户不存在");
        Map<String, Object> publicUser = new LinkedHashMap<>();
        publicUser.put("id", user.getId()); publicUser.put("username", user.getUsername());
        publicUser.put("nickname", user.getNickname()); publicUser.put("avatar", user.getAvatar());
        publicUser.put("role", user.getRole()); publicUser.put("campus", user.getCampus());
        publicUser.put("bio", user.getBio()); publicUser.put("createTime", user.getCreateTime());

        Map<String, Object> stats = defaultStats();
        Map<String, Object> statRow = statsMapper.selectSellerStats(id);
        if (statRow != null) stats.putAll(statRow);
        Map<String, Object> credit = defaultCredit();
        Map<String, Object> creditRow = statsMapper.selectSellerCredit(id);
        if (creditRow != null) credit.putAll(creditRow);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", publicUser); data.put("stats", stats); data.put("credit", credit);
        return Result.ok(data);
    }

    static Map<String, Object> defaultStats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalOrders", 0); m.put("completedOrders", 0); m.put("pendingShipOrders", 0);
        m.put("pendingReceiveOrders", 0); m.put("disputeOrders", 0);
        m.put("totalRevenue", BigDecimal.ZERO); m.put("completionRate", BigDecimal.ZERO);
        return m;
    }

    static Map<String, Object> defaultCredit() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("reviewCount", 0); m.put("avgRating", BigDecimal.ZERO);
        m.put("goodReviews", 0); m.put("goodRate", BigDecimal.ZERO);
        return m;
    }
}