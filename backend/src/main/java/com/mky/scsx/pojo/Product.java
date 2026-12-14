package com.mky.scsx.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("product")
public class Product {
    @TableId(value = "product_id", type = IdType.AUTO)
    private Integer productId;
    private String productName;
    private double productPrice;
    private double ratingScore;
    private Integer stockQuantity;
    @TableLogic
    private Integer productState;
}
