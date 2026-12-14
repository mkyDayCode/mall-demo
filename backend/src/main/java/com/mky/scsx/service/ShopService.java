package com.mky.scsx.service;

import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;

/**
 * C 端（买家前台）最小闭环：商品列表 → 立即购买 → 模拟支付。
 * 与后台管理接口完全隔离，只复用 product / order / pay 三张表。
 */
public interface ShopService {

    // 根据请求头里的 token 取当前登录用户名
    String getUsernameByToken(String token);

    // 上架商品列表
    ResponseMessage findOnSaleProducts(PageData pageData);

    // 单个订单详情（含是否已支付）
    ResponseMessage findOrder(String username, Double outTradeNo);

    // 立即购买：生成订单
    ResponseMessage buy(String username, Integer productId, Integer amount);

    // 模拟支付：写支付记录 + 扣库存
    ResponseMessage pay(String username, Double outTradeNo);

    // 我的订单
    ResponseMessage myOrders(String username, PageData pageData);

    // 购物车列表（含合计金额、合计件数）
    ResponseMessage findCart(String username);

    // 加入购物车：同一商品重复加入则累加数量
    ResponseMessage addToCart(String username, Integer productId, Integer amount);

    // 修改购物车中某条商品的数量
    ResponseMessage updateCartAmount(String username, Integer cartId, Integer amount);

    // 从购物车移除
    ResponseMessage removeCart(String username, Integer cartId);

    // 批量结算购物车：多选商品合并成一笔交易（共用同一个订单号）
    ResponseMessage checkoutCart(String username, String cartIds);

    // 取消订单（只允许取消未支付的订单）
    ResponseMessage cancelOrder(String username, Double outTradeNo);
}
