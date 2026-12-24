package com.sky.service;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import java.util.Map;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.vo.OrderSubmitVO;

public interface OrderService {
    OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO);

    void reminder(Long id);

    Map<String,Object> history(int offset);

    void cancel(Long id);

    void demoPayment(Long id);

    PageResult conditionSearch(OrdersPageQueryDTO query);

    OrderVO details(Long id);

    OrderStatisticsVO statistics();

    void confirm(Long id);

    void delivery(Long id);

    void complete(Long id);
}
