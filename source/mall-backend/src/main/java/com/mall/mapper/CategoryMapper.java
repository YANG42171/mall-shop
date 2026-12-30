package com.mall.mapper;

import com.mall.entity.Category;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface CategoryMapper {
    @Select("select * from goods_category order by sort asc, id asc")
    List<Category> findAll();
}
