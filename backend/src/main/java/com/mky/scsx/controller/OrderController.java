package com.mky.scsx.controller;

import com.mky.scsx.pojo.Order;
import com.mky.scsx.service.OrderService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
public class OrderController {
    @Autowired
    private OrderService orderService;

    //用户列表
    @GetMapping("/findOrders")
    public ResponseMessage findOrders(PageData pageData){
        return orderService.findOrders(pageData);
    }

    //新增订单
    @PostMapping("addOrder")
    public ResponseMessage addOrder(@RequestBody Order order){
        return orderService.addOrder(order);
    }

    //修改用户信息
    @PutMapping("/updateOrder")
    public ResponseMessage updateOrder(@RequestBody Order order){
        return orderService.updateOrder(order);
    }

    //删除用户信息
    @DeleteMapping("/deleteOrder/{orderId}")
    public ResponseMessage deleteOrder(@PathVariable Integer orderId){
        return orderService.deleteOrder(orderId);
    }
}
