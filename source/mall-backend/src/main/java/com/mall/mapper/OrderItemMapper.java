package com.mall.mapper;

import com.mall.entity.OrderItem;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface OrderItemMapper {

    @Insert("<script>insert into order_item(order_id,goods_id,spec_id,goods_name,spec_name,main_image,price,num) values " +
            "<foreach collection='list' item='i' separator=','>" +
            "(#{i.orderId},#{i.goodsId},#{i.specId},#{i.goodsName},#{i.specName},#{i.mainImage},#{i.price},#{i.num})" +
            "</foreach></script>")
    int batchInsert(@Param("list") List<OrderItem> list);

    @Select("select * from order_item where order_id=#{orderId}")
    List<OrderItem> listByOrder(Long orderId);
}
