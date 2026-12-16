package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

import java.util.List;

@Mapper
public interface DishFlavorMapper {
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertBatch(List<DishFlavor> flavors);

}
