package org.example.test_fin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.test_fin.common.Result;
import org.example.test_fin.entity.Category;
import org.example.test_fin.mapper.CategoryMapper;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryMapper categoryMapper;
    public CategoryController(CategoryMapper categoryMapper) { this.categoryMapper = categoryMapper; }
    @GetMapping
    public Result<List<Category>> list() {
        return Result.ok(categoryMapper.selectList(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort)));
    }
}