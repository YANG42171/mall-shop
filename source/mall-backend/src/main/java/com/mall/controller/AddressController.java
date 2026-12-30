package com.mall.controller;

import com.mall.common.Result;
import com.mall.dto.AddressDTO;
import com.mall.entity.Address;
import com.mall.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/address")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping("/list")
    public Result<List<Address>> list() {
        return Result.success(addressService.list());
    }

    @PostMapping("/save")
    public Result<Void> save(@Valid @RequestBody AddressDTO dto) {
        addressService.save(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.delete(id);
        return Result.success();
    }

    @PutMapping("/default/{id}")
    public Result<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(id);
        return Result.success();
    }
}
