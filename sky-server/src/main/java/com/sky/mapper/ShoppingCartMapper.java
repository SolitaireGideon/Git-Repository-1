package com.sky.mapper;

import org.apache.ibatis.annotations.Param;
import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {


    List<ShoppingCart> list(ShoppingCart shoppingCart);

    @Update("update shopping_cart set number = #{number} where id = #{id}")
    void updateNumberById(ShoppingCart cart);

    @Insert("insert into shopping_cart(name, image, user_id, dish_id, setmeal_id, dish_flavor, number, amount, create_time) " +
            "values (#{name}, #{image}, #{userId}, #{dishId}, #{setmealId}, #{dishFlavor}, #{number}, #{amount}, #{createTime})")
    void insert(ShoppingCart shoppingCart);

    @org.apache.ibatis.annotations.Select("select * from shopping_cart where user_id=#{userId} for update")
    List<ShoppingCart> lockCart(Long userId);

    @Delete("delete from shopping_cart where user_id=#{userId}")
    void cleanShoppingCart(Long userId);

    @Delete("delete from shopping_cart where id=#{id} and user_id=#{userId} and number=1")
    int deleteLast(@Param("id") Long id,@Param("userId") Long userId);

    @Update("update shopping_cart set number=number-1 where id=#{id} and user_id=#{userId} and number>1")
    int decrease(@Param("id") Long id,@Param("userId") Long userId);
}
