package com.mky.scsx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mky.scsx.pojo.Product;
import com.mky.scsx.pojo.User;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface ProductMapper extends BaseMapper<Product> {
    @Delete("delete from product where product_id = #{productId}")
    void deleteProduct(Integer productId);

    Page<Product> findProducts(@Param("page") Page<Product> pageInfo, @Param("param") String param);

    @Update("update product set product_state = 0 where product_id = #{productId}")
    void enableProduct(Integer productId);

    Page<User> findBlackProductList(Page<Product> pageInfo, String param);

    @Update("update product set product_name = #{productName}, product_price = #{productPrice}, " +
            "rating_score = #{ratingScore}, stock_quantity = #{stockQuantity} where product_id = #{productId}")
    void updateProduct(Integer productId, String productName, double productPrice, double ratingScore, Integer stockQuantity);

    // 下单支付时扣减库存：条件里带 stock_quantity >= amount，库存不足时影响行数为 0，避免超卖
    @Update("update product set stock_quantity = stock_quantity - #{amount} " +
            "where product_id = #{productId} and stock_quantity >= #{amount}")
    int deductStock(@Param("productId") Integer productId, @Param("amount") Integer amount);
}
