package com.mall.controller;

import com.mall.common.Result;
import com.mall.dto.CartDTO;
import com.mall.entity.Cart;
import com.mall.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/list")
    public Result<List<Cart>> list() {
        return Result.success(cartService.list());
    }

    @PostMapping("/add")
    public Result<Void> add(@Valid @RequestBody CartDTO dto) {
        cartService.add(dto);
        return Result.success();
    }

    @PutMapping("/update/num")
    public Result<Void> updateNum(@RequestParam Long id, @RequestParam Integer num) {
        cartService.updateNum(id, num);
        return Result.success();
    }

    @PutMapping("/update/check")
    public Result<Void> updateCheck(@RequestParam Long id, @RequestParam Integer checked) {
        cartService.updateChecked(id, checked);
        return Result.success();
    }

    @PutMapping("/checkAll")
    public Result<Void> checkAll(@RequestParam Integer checked) {
        cartService.checkAll(checked);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cartService.delete(id);
        return Result.success();
    }
}
