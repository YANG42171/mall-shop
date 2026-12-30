package com.mall.service;

import cn.dev33.satoken.stp.StpUtil;
import com.mall.common.BusinessException;
import com.mall.dto.CartDTO;
import com.mall.entity.Cart;
import com.mall.entity.GoodsSpec;
import com.mall.mapper.CartMapper;
import com.mall.mapper.GoodsSpecMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CartService {

    private final CartMapper cartMapper;
    private final GoodsSpecMapper specMapper;

    public CartService(CartMapper cartMapper, GoodsSpecMapper specMapper) {
        this.cartMapper = cartMapper;
        this.specMapper = specMapper;
    }

    private Long userId() {
        return StpUtil.getLoginIdAsLong();
    }

    public List<Cart> list() {
        return cartMapper.listByUser(userId());
    }

    public void add(CartDTO dto) {
        Long uid = userId();
        GoodsSpec spec = specMapper.findById(dto.getSpecId());
        if (spec == null) throw new BusinessException("商品规格不存在");
        if (spec.getStock() < dto.getNum()) throw new BusinessException("库存不足");

        Cart exist = cartMapper.findByUserAndSpec(uid, dto.getSpecId());
        if (exist != null) {
            int newNum = exist.getNum() + dto.getNum();
            if (newNum > spec.getStock()) throw new BusinessException("购物车数量超过库存");
            exist.setNum(newNum);
            exist.setChecked(1);
            cartMapper.update(exist);
        } else {
            Cart cart = new Cart();
            cart.setUserId(uid);
            cart.setSpecId(dto.getSpecId());
            cart.setNum(dto.getNum());
            cart.setChecked(dto.getChecked() == null ? 1 : dto.getChecked());
            cartMapper.insert(cart);
        }
    }

    public void updateNum(Long id, Integer num) {
        if (num == null || num < 1) throw new BusinessException("数量必须大于0");
        Cart cart = cartMapper.listByUser(userId()).stream()
                .filter(c -> c.getId().equals(id)).findFirst()
                .orElseThrow(() -> new BusinessException("购物车条目不存在"));
        if (num > cart.getStock()) throw new BusinessException("库存不足，最多购买" + cart.getStock() + "件");
        cartMapper.updateNum(id, userId(), num);
    }

    public void updateChecked(Long id, Integer checked) {
        cartMapper.updateChecked(id, userId(), checked);
    }

    public void checkAll(Integer checked) {
        cartMapper.updateAllChecked(userId(), checked);
    }

    public void delete(Long id) {
        cartMapper.delete(id, userId());
    }
}
