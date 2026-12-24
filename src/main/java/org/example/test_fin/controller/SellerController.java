package org.example.test_fin.controller;

import org.example.test_fin.common.*;
import org.example.test_fin.mapper.StatsMapper;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/seller")
public class SellerController {
    private final StatsMapper statsMapper;
    public SellerController(StatsMapper statsMapper) { this.statsMapper = statsMapper; }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        if (!Constants.ROLE_SELLER.equals(UserContext.getRole()) && !UserContext.isAdmin())
            throw new BusinessException(403, "仅卖家可查看销售统计");
        Long sellerId = UserContext.getUserId();
        Map<String, Object> stats = UserController.defaultStats();
        Map<String, Object> row = statsMapper.selectSellerStats(sellerId);
        if (row != null) stats.putAll(row);
        Map<String, Object> credit = UserController.defaultCredit();
        Map<String, Object> creditRow = statsMapper.selectSellerCredit(sellerId);
        if (creditRow != null) credit.putAll(creditRow);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("stats", stats); data.put("credit", credit);
        return Result.ok(data);
    }
}