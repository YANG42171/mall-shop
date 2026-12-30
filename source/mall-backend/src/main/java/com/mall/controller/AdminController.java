package com.mall.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.github.pagehelper.PageInfo;
import com.mall.common.Result;
import com.mall.dto.GoodsQueryDTO;
import com.mall.dto.GoodsSaveDTO;
import com.mall.entity.Goods;
import com.mall.entity.Orders;
import com.mall.entity.User;
import com.mall.mapper.UserMapper;
import com.mall.service.GoodsService;
import com.mall.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 后台管理接口：仅 admin 角色可访问（后端鉴权，而非仅隐藏按钮）
 */
@RestController
@RequestMapping("/admin")
@SaCheckRole("admin")
public class AdminController {

    private final GoodsService goodsService;
    private final OrderService orderService;
    private final UserMapper userMapper;

    public AdminController(GoodsService goodsService, OrderService orderService, UserMapper userMapper) {
        this.goodsService = goodsService;
        this.orderService = orderService;
        this.userMapper = userMapper;
    }

    @GetMapping("/goods/list")
    public Result<PageInfo<Goods>> goodsList(GoodsQueryDTO query) {
        return Result.success(goodsService.page(query));
    }

    @PostMapping("/goods/save")
    public Result<Void> goodsSave(@Valid @RequestBody GoodsSaveDTO dto) {
        goodsService.save(dto);
        return Result.success();
    }

    @PutMapping("/goods/status")
    public Result<Void> goodsStatus(@RequestParam Long id, @RequestParam Integer status) {
        goodsService.updateStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/goods/{id}")
    public Result<Void> goodsDelete(@PathVariable Long id) {
        goodsService.delete(id);
        return Result.success();
    }

    @GetMapping("/order/list")
    public Result<List<Orders>> orderList(@RequestParam(required = false) Integer status,
                                          @RequestParam(required = false) String orderNo) {
        return Result.success(orderService.adminList(status, orderNo));
    }

    @PutMapping("/order/status")
    public Result<Void> orderStatus(@RequestParam Long id, @RequestParam Integer status) {
        orderService.updateStatus(id, status);
        return Result.success();
    }

    @GetMapping("/user/list")
    public Result<List<User>> userList() {
        List<User> users = userMapper.listAll();
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }
}
