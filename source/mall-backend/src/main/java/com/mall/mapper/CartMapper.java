package com.mall.mapper;

import com.mall.entity.Cart;
import org.apache.ibatis.annotations.*;
import java.util.List;

public interface CartMapper {

    @Select("select ca.*, gs.spec_name, gs.price, gs.stock, gs.goods_id, " +
            "g.goods_name, g.main_image from cart ca " +
            "left join goods_spec gs on ca.spec_id=gs.id " +
            "left join goods g on gs.goods_id=g.id " +
            "where ca.user_id=#{userId} order by ca.create_time desc")
    List<Cart> listByUser(Long userId);

    @Select("select * from cart where user_id=#{userId} and spec_id=#{specId}")
    Cart findByUserAndSpec(@Param("userId") Long userId, @Param("specId") Long specId);

    @Insert("insert into cart(user_id,spec_id,num,checked) values(#{userId},#{specId},#{num},#{checked})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Cart cart);

    @Update("update cart set num=#{num}, checked=#{checked} where id=#{id} and user_id=#{userId}")
    int update(Cart cart);

    @Update("update cart set num=#{num} where id=#{id} and user_id=#{userId}")
    int updateNum(@Param("id") Long id, @Param("userId") Long userId, @Param("num") int num);

    @Update("update cart set checked=#{checked} where id=#{id} and user_id=#{userId}")
    int updateChecked(@Param("id") Long id, @Param("userId") Long userId, @Param("checked") Integer checked);

    @Update("update cart set checked=#{checked} where user_id=#{userId}")
    int updateAllChecked(@Param("userId") Long userId, @Param("checked") Integer checked);

    @Delete("delete from cart where id=#{id} and user_id=#{userId}")
    int delete(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("<script>delete from cart where user_id=#{userId} and id in " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach></script>")
    int deleteByIds(@Param("userId") Long userId, @Param("ids") List<Long> ids);

    @Delete("delete from cart where user_id=#{userId} and checked=1")
    int deleteChecked(Long userId);
}
