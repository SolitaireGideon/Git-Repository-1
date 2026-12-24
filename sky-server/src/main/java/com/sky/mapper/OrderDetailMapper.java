package com.sky.mapper;

import org.apache.ibatis.annotations.Param;
import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderDetailMapper {


    void insertBatch(List<OrderDetail> orderDetailList);


    @Select("select od.name,sum(od.number) as number from order_detail od left join orders o on o.id=od.order_id where o.order_time>=#{min} and o.order_time<=#{max} and o.status = #{status} group by od.name order by sum(od.number) desc limit 10 ")
    List<GoodsSalesDTO> getTop10ByMap(Map map);

    List<OrderDetail> listByOrderIds(@Param("ids") List<Long> ids);
}
