package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface UserMapper {
    @Select("select * from user where username=#{username}")
    User getByUsername(String username);
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into user(username, password, name, phone, sex, id_number, avatar, create_time) VALUE (#{username}, #{password}, #{name}, #{phone}, #{sex}, #{idNumber}, #{avatar}, #{createTime})")
    void insert(User newUser);

    Integer countByMap(Map mapTotal);
}
