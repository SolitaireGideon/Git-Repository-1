package com.sky.mapper;

import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {

    void insert(Orders orders);
    @Select("select * from orders where status=#{status} and order_time<#{time}")
    List<Orders> getByStatusAndTime(Integer status, LocalDateTime time);

    void update(Orders orders);

    @Select("select * from orders where id=#{id}")
    Orders getById(Long id);

    @Select("select sum(amount) from orders where order_time>#{min} and order_time<#{max} and status=#{status}")
    BigDecimal sumByMap(Map map);

    @Select("select count(*) from orders where order_time > #{min} and order_time< #{max}")
    Integer countByMap(Map map);
    @Select("select count(*) from orders where order_time > #{min} and order_time < #{max} and status = 5")
    Integer countCompletedByMap(Map map);
    @Select("select count(*) from orders where order_time > #{min} and order_time < #{max} and status = 6")
    Integer countCancelByMap(Map map);
}
