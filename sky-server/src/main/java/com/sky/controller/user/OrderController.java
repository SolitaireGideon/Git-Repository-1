package com.sky.controller.user;

import java.util.Map;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderSubmitVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("UserOrderController")
@RequestMapping("/user/order")
@Slf4j
public class OrderController {
    @Autowired
    private OrderService orderService;
    @PostMapping("/submit")
    public Result<OrderSubmitVO> submit(@RequestBody OrdersSubmitDTO ordersSubmitDTO){
        log.info("submit");
        OrderSubmitVO orderSubmitVO = orderService.submitOrder(ordersSubmitDTO);
        return Result.success(orderSubmitVO);
    }

    @GetMapping("reminder/{id}")
    public Result reminder(@PathVariable Long id){
        log.info("reminder");
        orderService.reminder(id);
        return Result.success();
    }

    @GetMapping("/historyOrders")
    public Result<Map<String,Object>> history(@RequestParam(defaultValue="0") int offset){
        return Result.success(orderService.history(offset));
    }

    @PutMapping("/cancel/{id}")
    public Result cancel(@PathVariable Long id){
        orderService.cancel(id);
        return Result.success();
    }

    @PutMapping("/demoPayment/{id}")
    public Result pay(@PathVariable Long id){
        orderService.demoPayment(id);
        return Result.success();
    }
}
