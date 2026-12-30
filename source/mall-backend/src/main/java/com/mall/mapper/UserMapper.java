package com.mall.mapper;

import com.mall.entity.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

public interface UserMapper {

    @Select("select * from sys_user where username = #{username}")
    User findByUsername(String username);

    @Select("select * from sys_user where id = #{id}")
    User findById(Long id);

    @Insert("insert into sys_user(username,password,nickname,phone,role) " +
            "values(#{username},#{password},#{nickname},#{phone},#{role})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("update sys_user set nickname=#{nickname}, phone=#{phone}, avatar=#{avatar} where id=#{id}")
    int updateProfile(User user);

    @Select("select id,username,nickname,phone,role,avatar,create_time from sys_user order by create_time desc")
    List<User> listAll();
}
