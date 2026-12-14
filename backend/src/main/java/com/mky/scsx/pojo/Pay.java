package com.mky.scsx.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Data//提供了get、set、toString方法
@AllArgsConstructor//全参数构造函数
@NoArgsConstructor//无参数构造函数
@TableName(value = "pay")
public class Pay {
    //设置主键自增id
    @TableId(value = "pay_id",type= IdType.AUTO)
    private Integer payId;
    //商户订单号为0时表示逻辑上的删除
    @TableLogic
    private Integer payState;
    private Double outTradeNo;
    private Double tradeNo;
    private String productName;
    private Double totalAmount;
    private String createTime;
    private String username;
}
