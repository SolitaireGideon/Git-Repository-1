package com.sky.controller.admin;

import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Slf4j
public class ShopController {
    @Autowired
    private RedisTemplate redisTemplate;

    @PutMapping("/{status}")
    public Result setStatus(Integer Status){
        log.info("status:{}",Status);
        redisTemplate.opsForValue().set("status",Status);
        return   Result.success();
    }
    @GetMapping("/status")
    public Result<Integer> getStatus(){
        log.info("status:{}",redisTemplate.opsForValue().get("status"));
        Integer status = (Integer) redisTemplate.opsForValue().get("status");
        return  Result.success(status);
    }
}
