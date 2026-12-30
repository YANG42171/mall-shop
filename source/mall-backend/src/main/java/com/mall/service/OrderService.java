package com.mall.service;

import cn.dev33.satoken.stp.StpUtil;
import com.mall.common.BusinessException;
import com.mall.dto.OrderCreateDTO;
import com.mall.entity.*;
import com.mall.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper itemMapper;
    private final CartMapper cartMapper;
    private final GoodsSpecMapper specMapper;
    private final GoodsMapper goodsMapper;
    private final AddressMapper addressMapper;

    public OrderService(OrderMapper orderMapper, OrderItemMapper itemMapper, CartMapper cartMapper,
                        GoodsSpecMapper specMapper, GoodsMapper goodsMapper, AddressMapper addressMapper) {
        this.orderMapper = orderMapper;
        this.itemMapper = itemMapper;
        this.cartMapper = cartMapper;
        this.specMapper = specMapper;
        this.goodsMapper = goodsMapper;
        this.addressMapper = addressMapper;
    }

    private Long userId() {
        return StpUtil.getLoginIdAsLong();
    }

    /**
     * 下单：事务内完成 库存条件扣减 -> 订单主表 -> 明细快照 -> 清空购物车 -> 增加销量
     */
    @Transactional(rollbackFor = Exception.class)
    public Long create(OrderCreateDTO dto) {
        Long uid = userId();

        Address address = addressMapper.findByIdAndUser(dto.getAddressId(), uid);
        if (address == null) throw new BusinessException("请选择有效的收货地址");

        List<Cart> all = cartMapper.listByUser(uid);
        List<Cart> chosen;
        if (dto.getCartIds() != null && !dto.getCartIds().isEmpty()) {
            Set<Long> ids = new HashSet<>(dto.getCartIds());
            chosen = all.stream().filter(c -> ids.contains(c.getId())).collect(Collectors.toList());
        } else {
            chosen = all.stream().filter(c -> c.getChecked() != null && c.getChecked() == 1).collect(Collectors.toList());
        }
        if (chosen.isEmpty()) throw new BusinessException("请选择要结算的商品");

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (Cart cart : chosen) {
            GoodsSpec spec = specMapper.findById(cart.getSpecId());
            if (spec == null) throw new BusinessException("商品规格已下架");
            // 条件更新扣库存，影响行数0代表库存不足，抛异常整体回滚
            int rows = specMapper.deductStock(spec.getId(), cart.getNum());
            if (rows == 0) {
                throw new BusinessException("【" + cart.getGoodsName() + " " + cart.getSpecName() + "】库存不足");
            }
            BigDecimal lineTotal = spec.getPrice().multiply(BigDecimal.valueOf(cart.getNum()));
            total = total.add(lineTotal);

            OrderItem item = new OrderItem();
            item.setGoodsId(spec.getGoodsId());
            item.setSpecId(spec.getId());
            item.setGoodsName(cart.getGoodsName());
            item.setSpecName(cart.getSpecName());
            item.setMainImage(cart.getMainImage());
            item.setPrice(spec.getPrice());
            item.setNum(cart.getNum());
            items.add(item);

            goodsMapper.addSales(spec.getGoodsId(), cart.getNum());
        }

        Orders order = new Orders();
        order.setOrderNo(generateOrderNo());
        order.setUserId(uid);
        order.setTotalAmount(total);
        order.setStatus(0);
        order.setReceiver(address.getReceiver());
        order.setPhone(address.getPhone());
        order.setAddress((address.getProvince() == null ? "" : address.getProvince())
                + (address.getCity() == null ? "" : address.getCity())
                + (address.getDistrict() == null ? "" : address.getDistrict()) + address.getDetail());
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);

        for (OrderItem item : items) item.setOrderId(order.getId());
        itemMapper.batchInsert(items);

        List<Long> cartIds = chosen.stream().map(Cart::getId).collect(Collectors.toList());
        cartMapper.deleteByIds(uid, cartIds);

        return order.getId();
    }

    public List<Orders> myOrders() {
        List<Orders> orders = orderMapper.listByUser(userId());
        orders.forEach(o -> o.setItems(itemMapper.listByOrder(o.getId())));
        return orders;
    }

    public Orders detail(Long id) {
        Orders order = orderMapper.findById(id);
        if (order == null) throw new BusinessException("订单不存在");
        if (!order.getUserId().equals(userId()) && !StpUtil.hasRole("admin")) {
            throw new BusinessException(403, "无权查看该订单");
        }
        order.setItems(itemMapper.listByOrder(id));
        return order;
    }

    public List<Orders> adminList(Integer status, String orderNo) {
        List<Orders> orders = orderMapper.listAll(status, orderNo);
        orders.forEach(o -> o.setItems(itemMapper.listByOrder(o.getId())));
        return orders;
    }

    public void updateStatus(Long id, Integer status) {
        orderMapper.updateStatus(id, status);
    }

    private String generateOrderNo() {
        return "M" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
    }
}
