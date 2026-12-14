package com.mky.scsx.controller;

import com.mky.scsx.service.ShopService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * C 端买家接口。统一放在 /shop 前缀下，登录拦截器只校验 token，不要求管理员角色。
 */
@RestController
@RequestMapping("/shop")
public class ShopController {

    @Resource
    private ShopService shopService;

    // 商品列表（只返回上架商品）
    @GetMapping("/products")
    public ResponseMessage products(PageData pageData) {
        return shopService.findOnSaleProducts(pageData);
    }

    // 订单详情：用于支付页刷新后仍能拿到订单信息
    @GetMapping("/order")
    public ResponseMessage order(@RequestHeader("authorization") String token,
                                 @RequestParam(required = false) Double outTradeNo) {
        String username = shopService.getUsernameByToken(token);
        return shopService.findOrder(username, outTradeNo);
    }

    // 立即购买
    @PostMapping("/buy")
    public ResponseMessage buy(@RequestHeader("authorization") String token,
                               @RequestParam(required = false) Integer productId,
                               @RequestParam(required = false) Integer amount) {
        String username = shopService.getUsernameByToken(token);
        return shopService.buy(username, productId, amount);
    }

    // 模拟支付
    @PostMapping("/pay")
    public ResponseMessage pay(@RequestHeader("authorization") String token,
                               @RequestParam(required = false) Double outTradeNo) {
        String username = shopService.getUsernameByToken(token);
        return shopService.pay(username, outTradeNo);
    }

    // 我的订单
    @GetMapping("/myOrders")
    public ResponseMessage myOrders(@RequestHeader("authorization") String token, PageData pageData) {
        String username = shopService.getUsernameByToken(token);
        return shopService.myOrders(username, pageData);
    }

    // 取消订单（仅未支付）
    @PostMapping("/order/cancel")
    public ResponseMessage cancelOrder(@RequestHeader("authorization") String token,
                                       @RequestParam(required = false) Double outTradeNo) {
        String username = shopService.getUsernameByToken(token);
        return shopService.cancelOrder(username, outTradeNo);
    }

    // 购物车列表
    @GetMapping("/cart")
    public ResponseMessage cart(@RequestHeader("authorization") String token) {
        String username = shopService.getUsernameByToken(token);
        return shopService.findCart(username);
    }

    // 加入购物车
    @PostMapping("/cart")
    public ResponseMessage addCart(@RequestHeader("authorization") String token,
                                   @RequestParam(required = false) Integer productId,
                                   @RequestParam(required = false) Integer amount) {
        String username = shopService.getUsernameByToken(token);
        return shopService.addToCart(username, productId, amount);
    }

    // 修改数量
    @PutMapping("/cart")
    public ResponseMessage updateCart(@RequestHeader("authorization") String token,
                                      @RequestParam(required = false) Integer cartId,
                                      @RequestParam(required = false) Integer amount) {
        String username = shopService.getUsernameByToken(token);
        return shopService.updateCartAmount(username, cartId, amount);
    }

    // 移出购物车
    @DeleteMapping("/cart/{cartId}")
    public ResponseMessage removeCart(@RequestHeader("authorization") String token,
                                      @PathVariable Integer cartId) {
        String username = shopService.getUsernameByToken(token);
        return shopService.removeCart(username, cartId);
    }

    // 批量结算购物车（cartIds 用逗号分隔，例如 3,4,5）
    @PostMapping("/cart/checkout")
    public ResponseMessage checkoutCart(@RequestHeader("authorization") String token,
                                        @RequestParam(required = false) String cartIds) {
        String username = shopService.getUsernameByToken(token);
        return shopService.checkoutCart(username, cartIds);
    }
}
