package com.mall.controller;

import com.mall.common.Result;
import com.mall.dto.OrderCreateDTO;
import com.mall.entity.Orders;
import com.mall.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create")
    public Result<Long> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.success(orderService.create(dto));
    }

    @GetMapping("/list")
    public Result<List<Orders>> list() {
        return Result.success(orderService.myOrders());
    }

    @GetMapping("/{id}")
    public Result<Orders> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }
}
