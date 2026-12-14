package com.mky.scsx.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "`order`")//order是关键字，所以要加单引号
public class Order {
    //主键自增
    @TableId(value = "order_id",type = IdType.AUTO)
    private Integer orderId;
    @TableField(value = "out_trade_no")
    private double outTradeNo;
    private String productName;
    @Column(precision = 10, scale = 2)//控制精度为10，小数位数为2
    private BigDecimal productPrice;
    private String shoppingCarUsername;
    private String productAmount;
    private String createTime;
    // 订单状态：0 待支付，1 已支付，2 已取消
    private Integer orderState;
}
