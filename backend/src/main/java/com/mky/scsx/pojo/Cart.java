package com.mky.scsx.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 购物车。沿用项目原有的 cart 表结构（没有 product_id，按商品名关联 product）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("cart")
public class Cart {
    @TableId(value = "cart_id", type = IdType.AUTO)
    private Integer cartId;
    private String productName;
    private Double productPrice;
    // 购买数量
    private Integer productNum;
    private String createTime;
    private String userName;
}
