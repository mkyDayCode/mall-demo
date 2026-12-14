package com.mky.scsx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mky.scsx.mapper.OrderMapper;
import com.mky.scsx.pojo.Order;
import com.mky.scsx.service.OrderService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Service
public class OrderServiceImpl implements OrderService {
    @Resource
    private OrderMapper orderMapper;

    //模糊查询
    @Override
    public ResponseMessage findOrders(PageData pageData) {
        Integer page = pageData.getPage();
        Integer size = pageData.getSize();
        String param = pageData.getParam();
        Page<Order> pageInfo = new Page<>(page,size);
        Page<Order> orders = orderMapper.selectPage(pageInfo,
                new QueryWrapper<Order>().like(param!=null && !"".equals(param),"product_name",param));
        return new ResponseMessage(200,"订单列表",orders);
    }

    //新增
    @Override
    public ResponseMessage addOrder(Order order){
        //获取订单字段
        Double outTradeNo  = order.getOutTradeNo();
        String productName = order.getProductName();
        BigDecimal productPrice = order.getProductPrice();
        String shoppingCarUsername = order.getShoppingCarUsername();
        String productAmount = order.getProductAmount();

        //验证是否有为null
        if(StringUtils.isEmpty(outTradeNo)){
            return new ResponseMessage(500,"请输入订单号");
        }
        if(StringUtils.isEmpty(productName)){
            return new ResponseMessage(500,"请输入商品名");
        }
        if(StringUtils.isEmpty(productPrice)){
            return new ResponseMessage(500,"请输入商品价格");
        }
        if(StringUtils.isEmpty(shoppingCarUsername)){
            return new ResponseMessage(500,"请输入购买人");
        }
        if(StringUtils.isEmpty(productAmount)){
            return new ResponseMessage(500,"请输入购买数量");
        }
        //验证订单号是否存在
        QueryWrapper<Order>queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("out_trade_no",outTradeNo);

        //调用mp提供的查询方法
        List<Order> orders = orderMapper.selectList(queryWrapper);
        //判断账号和邮箱是否能查询出来数据，集合需要使用size方法判断其大小来判断是否有数据，为0表示没有数据
        if(orders.size()>0){
            return new ResponseMessage(500,"订单号已存在");
        }
        //没有这个账号和邮箱的情况，先新增user表数据，再新增user_role_rel表数据
        /*
         *insert方法:mp提供的新增方法
         **/
        try {
            // 获取当前日期(使用默认系统时区)
            LocalDateTime currentTime = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String formattedDateTime = currentTime.format(formatter).replace("T", " ");
            // 将获取的当前日期设置到order对象的createTime属性
            order.setCreateTime(formattedDateTime);
            System.out.println(currentTime);
            // 执行插入操作
            orderMapper.insert(order);
            return new ResponseMessage(200,"新增成功");
        }catch (Exception e){
            System.out.println("发生错误"+e);
            return new ResponseMessage(500,"新增失败");
        }
    }

    //修改
    @Override
    public ResponseMessage updateOrder(Order order){
        Integer orderId = order.getOrderId();
        Double outTradeNo  = order.getOutTradeNo();
        String productName = order.getProductName();
        BigDecimal productPrice = order.getProductPrice();
        String shoppingCarUsername = order.getShoppingCarUsername();
        String productAmount = order.getProductAmount();
        Order findOrder = orderMapper.selectOne(new QueryWrapper<Order>().eq("out_trade_no",outTradeNo));
        if(Objects.nonNull(findOrder)){
            Integer findOrderId = findOrder.getOrderId();
            if(orderId.equals(findOrderId)){
                //相同修改订单号
                //修改订单信息,不改订单人姓名
                Order updateOrder = new Order();
                updateOrder.setOrderId(orderId);
                updateOrder.setOutTradeNo(outTradeNo);
                updateOrder.setProductName(productName);
                updateOrder.setProductPrice(productPrice);
                updateOrder.setProductAmount(productAmount);
                orderMapper.updateById(updateOrder);
                return new ResponseMessage(200,"修改成功");
            }else {
                //不相同
                return new ResponseMessage(500,"订单号已存在");
            }
        }
        //没有查询出来，需要修改全部信息
        Order updateOrder = new Order();
        updateOrder.setOrderId(orderId);
        updateOrder.setOutTradeNo(outTradeNo);
        updateOrder.setProductName(productName);
        updateOrder.setProductPrice(productPrice);
        updateOrder.setShoppingCarUsername(shoppingCarUsername);
        updateOrder.setProductAmount(productAmount);
        orderMapper.updateById(updateOrder);
        return new ResponseMessage(200,"修改成功");
    }

    //删除
    //删除用户信息
    @Override
    public ResponseMessage deleteOrder(Integer orderId){
        try{
            orderMapper.deleteById(orderId);
            return new ResponseMessage(200,"删除成功");
        }catch (Exception e){
            System.out.println("发生错误"+e);
            return new ResponseMessage(500,"删除失败");
        }
    }



}
