package com.mall.controller;

import com.github.pagehelper.PageInfo;
import com.mall.common.Result;
import com.mall.dto.GoodsQueryDTO;
import com.mall.entity.Category;
import com.mall.entity.Goods;
import com.mall.service.GoodsService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/goods")
public class GoodsController {

    private final GoodsService goodsService;

    public GoodsController(GoodsService goodsService) {
        this.goodsService = goodsService;
    }

    /** 商品分页：关键词、分类、品牌组合筛选，游客可访问 */
    @GetMapping("/list")
    public Result<PageInfo<Goods>> list(GoodsQueryDTO query) {
        // 前台只展示上架商品；后台走 /admin/goods/list
        query.setStatus(1);
        return Result.success(goodsService.page(query));
    }

    @GetMapping("/category")
    public Result<List<Category>> category() {
        return Result.success(goodsService.categories());
    }

    @GetMapping("/{id}")
    public Result<Goods> detail(@PathVariable Long id) {
        return Result.success(goodsService.detail(id));
    }
}
