package com.mall.mapper;

import com.mall.entity.Address;
import org.apache.ibatis.annotations.*;
import java.util.List;

public interface AddressMapper {

    @Select("select * from user_address where user_id=#{userId} order by is_default desc, create_time desc")
    List<Address> listByUser(Long userId);

    @Select("select * from user_address where id=#{id} and user_id=#{userId}")
    Address findByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    @Insert("insert into user_address(user_id,receiver,phone,province,city,district,detail,is_default) " +
            "values(#{userId},#{receiver},#{phone},#{province},#{city},#{district},#{detail},#{isDefault})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Address a);

    @Update("update user_address set receiver=#{receiver},phone=#{phone},province=#{province},city=#{city}," +
            "district=#{district},detail=#{detail},is_default=#{isDefault} where id=#{id} and user_id=#{userId}")
    int update(Address a);

    @Delete("delete from user_address where id=#{id} and user_id=#{userId}")
    int delete(@Param("id") Long id, @Param("userId") Long userId);

    @Update("update user_address set is_default=0 where user_id=#{userId}")
    int clearDefault(Long userId);

    @Update("update user_address set is_default=1 where id=#{id} and user_id=#{userId}")
    int setDefault(@Param("id") Long id, @Param("userId") Long userId);
}
