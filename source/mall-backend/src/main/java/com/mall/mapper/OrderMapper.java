package com.mall.mapper;

import com.mall.entity.Orders;
import org.apache.ibatis.annotations.*;
import java.util.List;

public interface OrderMapper {

    @Insert("insert into orders(order_no,user_id,total_amount,status,receiver,phone,address,remark) " +
            "values(#{orderNo},#{userId},#{totalAmount},#{status},#{receiver},#{phone},#{address},#{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Orders order);

    @Select("select * from orders where id=#{id}")
    Orders findById(Long id);

    @Select("select o.*, u.username from orders o left join sys_user u on o.user_id=u.id " +
            "where o.user_id=#{userId} order by o.create_time desc")
    List<Orders> listByUser(Long userId);

    @Select("<script>select o.*, u.username from orders o left join sys_user u on o.user_id=u.id where 1=1 " +
            "<if test='status != null'> and o.status=#{status} </if>" +
            "<if test='orderNo != null and orderNo != \"\"'> and o.order_no like concat('%',#{orderNo},'%') </if>" +
            " order by o.create_time desc</script>")
    List<Orders> listAll(@Param("status") Integer status, @Param("orderNo") String orderNo);

    @Update("update orders set status=#{status} where id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
