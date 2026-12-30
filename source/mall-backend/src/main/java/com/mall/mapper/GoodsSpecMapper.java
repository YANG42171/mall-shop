package com.mall.mapper;

import com.mall.entity.GoodsSpec;
import org.apache.ibatis.annotations.*;
import java.util.List;

public interface GoodsSpecMapper {

    @Select("select * from goods_spec where goods_id=#{goodsId} order by id asc")
    List<GoodsSpec> findByGoodsId(Long goodsId);

    @Select("select * from goods_spec where id=#{id}")
    GoodsSpec findById(Long id);

    @Insert("insert into goods_spec(goods_id,spec_name,price,stock,sku_code) " +
            "values(#{goodsId},#{specName},#{price},#{stock},#{skuCode})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(GoodsSpec spec);

    @Update("update goods_spec set spec_name=#{specName},price=#{price},stock=#{stock},sku_code=#{skuCode} where id=#{id}")
    int update(GoodsSpec spec);

    @Delete("delete from goods_spec where goods_id=#{goodsId}")
    int deleteByGoodsId(Long goodsId);

    /** 条件扣库存：库存不足时影响行数为 0，防止超卖 */
    @Update("update goods_spec set stock = stock - #{num} where id=#{specId} and stock >= #{num}")
    int deductStock(@Param("specId") Long specId, @Param("num") int num);

    @Update("update goods_spec set stock = stock + #{num} where id=#{specId}")
    int addStock(@Param("specId") Long specId, @Param("num") int num);
}
