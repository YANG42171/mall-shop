package com.mall.mapper;

import com.mall.dto.GoodsQueryDTO;
import com.mall.entity.Goods;
import org.apache.ibatis.annotations.*;
import java.util.List;

public interface GoodsMapper {

    @Select("<script>" +
            "select g.*, c.name as category_name from goods g " +
            "left join goods_category c on g.category_id = c.id where 1=1 " +
            "<if test='name != null and name != \"\"'> and g.goods_name like concat('%',#{name},'%') </if>" +
            "<if test='categoryId != null'> and g.category_id = #{categoryId} </if>" +
            "<if test='brand != null and brand != \"\"'> and g.brand = #{brand} </if>" +
            "<if test='status != null'> and g.status = #{status} </if>" +
            " order by g.create_time desc" +
            "</script>")
    List<Goods> selectPage(GoodsQueryDTO query);

    @Select("select g.*, c.name as category_name from goods g left join goods_category c " +
            "on g.category_id=c.id where g.id=#{id}")
    Goods findById(Long id);

    @Insert("insert into goods(category_id,goods_name,brand,subtitle,main_image,detail,status,sales) " +
            "values(#{categoryId},#{goodsName},#{brand},#{subtitle},#{mainImage},#{detail},#{status},0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Goods g);

    @Update("update goods set category_id=#{categoryId},goods_name=#{goodsName},brand=#{brand}," +
            "subtitle=#{subtitle},main_image=#{mainImage},detail=#{detail},status=#{status} where id=#{id}")
    int update(Goods g);

    @Update("update goods set status=#{status} where id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("delete from goods where id=#{id}")
    int deleteById(Long id);

    @Update("update goods set sales = sales + #{num} where id=#{id}")
    int addSales(@Param("id") Long id, @Param("num") int num);
}
