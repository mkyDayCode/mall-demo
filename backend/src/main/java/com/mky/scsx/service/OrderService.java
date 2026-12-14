package com.mky.scsx.service;


import com.mky.scsx.pojo.Order;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;

public interface OrderService {
    //模糊查询
    ResponseMessage findOrders(PageData pageData);
    //新增
    ResponseMessage addOrder(Order order);
    //修改
    ResponseMessage updateOrder(Order order);
    //真删除
    ResponseMessage deleteOrder(Integer order);
}
