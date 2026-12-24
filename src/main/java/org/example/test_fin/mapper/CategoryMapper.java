package org.example.test_fin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.test_fin.entity.Category;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
