package com.sky.mapper;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.vo.OrderStatisticsVO;
import org.apache.ibatis.annotations.Param;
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

    @Update("update orders set status=6,cancel_reason='订单超时,自动取消',cancel_time=#{now} where status=1 and pay_status=0 and order_time<=#{cutoff}")
    int expire(@org.apache.ibatis.annotations.Param("now") LocalDateTime now,@org.apache.ibatis.annotations.Param("cutoff") LocalDateTime cutoff);
    @Select("select * from orders where status=#{status} and order_time<#{time}")
    List<Orders> getByStatusAndTime(Integer status, LocalDateTime time);

    void update(Orders orders);

    @Select("select * from orders where id=#{id}")
    Orders getById(Long id);

    @Select("select sum(amount) from orders where order_time>=#{min} and order_time<=#{max} and status=#{status}")
    BigDecimal sumByMap(Map map);

    Integer countByMap(Map map);
    @Select("select count(*) from orders where order_time > #{min} and order_time < #{max} and status = 5")
    Integer countCompletedByMap(Map map);
    @Select("select count(*) from orders where order_time > #{min} and order_time < #{max} and status = 6")
    Integer countCancelByMap(Map map);

    @Select("select * from orders where user_id=#{userId} order by id desc limit 20 offset #{offset}")
    List<Orders> history(@Param("userId") Long userId,@Param("offset") int offset);

    @Update("update orders set status=6,cancel_reason='用户取消',cancel_time=#{now} "+
            "where id=#{id} and user_id=#{userId} and status=1 and pay_status=0 and order_time>#{cutoff}")
    int cancelPending(@Param("id") Long id,@Param("userId") Long userId,
                      @Param("now") LocalDateTime now,@Param("cutoff") LocalDateTime cutoff);

    @Update("update orders set status=2,pay_status=1,pay_method=99,checkout_time=#{now} "+
            "where id=#{id} and user_id=#{userId} and status=1 and pay_status=0 and order_time>#{cutoff}")
    int demoPayment(@Param("id") Long id,@Param("userId") Long userId,
                    @Param("now") LocalDateTime now,@Param("cutoff") LocalDateTime cutoff);

    List<Orders> conditionSearch(OrdersPageQueryDTO query);

    @Select("select count(case when status=2 then 1 end) as toBeConfirmed,"+
            "count(case when status=3 then 1 end) as confirmed,"+
            "count(case when status=4 then 1 end) as deliveryInProgress from orders where pay_status=1")
    OrderStatisticsVO statistics();

    @Update("update orders set status=3 where id=#{id} and status=2 and pay_status=1")
    int confirm(Long id);

    @Update("update orders set status=4 where id=#{id} and status=3 and pay_status=1")
    int delivery(Long id);

    @Update("update orders set status=5,delivery_time=#{time} where id=#{id} and status=4 and pay_status=1")
    int complete(@Param("id") Long id,@Param("time") LocalDateTime time);
}
