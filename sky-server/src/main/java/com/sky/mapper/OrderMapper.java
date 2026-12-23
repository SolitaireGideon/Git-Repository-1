package com.sky.mapper;

import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {

    void insert(Orders orders);
    @Select("select * from orders where status=#{status} and order_time<#{time}")
    List<Orders> getByStatusAndTime(Integer status, LocalDateTime time);

    void update(Orders orders);

    @Select("select * from orders where id=#{id}")
    Orders getById(Long id);
}
