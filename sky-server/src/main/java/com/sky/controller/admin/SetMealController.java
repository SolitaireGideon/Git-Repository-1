package com.sky.controller.admin;


import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetMealService;
import com.sky.vo.SetmealVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/admin/setmeal")
public class SetMealController {
    @Autowired
    SetMealService setMealService;

    @PostMapping
    @CacheEvict(cacheNames = "SetMealCache", key = "#setmealDTO.categoryId")
    public Result addSetMeal(SetmealDTO setmealDTO){
        log.info("add set meal");
        setMealService.add(setmealDTO);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult> pageQuery(SetmealPageQueryDTO setmealPageQueryDTO){
        log.info("pageQuery setmeal");
        PageResult pageResult = setMealService.pageQuery(setmealPageQueryDTO);
        return Result.success(pageResult);
    }

    @PutMapping
    @CacheEvict(cacheNames = "SetMealCache", allEntries = true)
    public Result updateSetMeal(SetmealDTO setmealDTO){
        log.info("update set meal");
        setMealService.update(setmealDTO);
        return Result.success();
    }

    @PostMapping("/status/{status}")
    @CacheEvict(cacheNames = "SetMealCache", allEntries = true)
    public Result updateSetMealStatus(@PathVariable Integer status , Long id){
        log.info("update set meal");
        setMealService.updateSetMealStatus(status,id);
        return Result.success();
    }

    @DeleteMapping
    @CacheEvict(cacheNames = "SetMealCache", allEntries = true)
    public Result deleteSetMeal(@RequestParam List<Long> ids){
        log.info("delete set meal");
        setMealService.deleteBatch(ids);
        return  Result.success();
    }

    @GetMapping("/{id}")
    public Result<SetmealVO> getSetMealById(@PathVariable Long id){
        log.info("get set meal");
        SetmealVO setMealVo = setMealService.getSetMealById(id);
        return Result.success(setMealVo);
    }
}


































