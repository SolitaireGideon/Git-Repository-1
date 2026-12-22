package com.sky.controller.user;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.result.Result;
import com.sky.service.ShoppingCartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user/shoppingCart")
@Slf4j
public class ShoppingCartController {
    @Autowired
    private ShoppingCartService shoppingCartService;

    public Result addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        log.info("addShoppingCart");
        shoppingCartService.addShoppingCart(shoppingCartDTO);
        return Result.success();
    }

    public Result<List<ShoppingCart>> list() {
        log.info("list");
        List<ShoppingCart> list=shoppingCartService.showShoppingCart();
        return Result.success(list);
    }

    public Result clean(){
        log.info("clean");
        shoppingCartService.shoppingCartClean();
        return Result.success();
    }
}

