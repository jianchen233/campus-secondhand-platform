package org.example.test_fin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.test_fin.common.Result;
import org.example.test_fin.entity.Announcement;
import org.example.test_fin.mapper.AnnouncementMapper;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {
    private final AnnouncementMapper announcementMapper;
    public AnnouncementController(AnnouncementMapper announcementMapper) { this.announcementMapper = announcementMapper; }
    @GetMapping
    public Result<List<Announcement>> list() {
        return Result.ok(announcementMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getStatus, 1).orderByDesc(Announcement::getCreateTime)));
    }
}