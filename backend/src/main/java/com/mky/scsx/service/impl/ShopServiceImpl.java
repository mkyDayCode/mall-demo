package com.mky.scsx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mky.scsx.mapper.CartMapper;
import com.mky.scsx.mapper.OrderMapper;
import com.mky.scsx.mapper.PayMapper;
import com.mky.scsx.mapper.ProductMapper;
import com.mky.scsx.pojo.Cart;
import com.mky.scsx.pojo.Order;
import com.mky.scsx.pojo.Pay;
import com.mky.scsx.pojo.Product;
import com.mky.scsx.pojo.User;
import com.mky.scsx.service.ShopService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ShopServiceImpl implements ShopService {

    private static final String TOKEN_PREFIX = "login:token:";

    @Resource
    private ProductMapper productMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private PayMapper payMapper;

    @Resource
    private CartMapper cartMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public String getUsernameByToken(String token) {
        if (StringUtils.isEmpty(token)) {
            return null;
        }
        Object cached = redisTemplate.opsForValue().get(TOKEN_PREFIX + token);
        if (!(cached instanceof User)) {
            return null;
        }
        return ((User) cached).getUsername();
    }

    @Override
    public ResponseMessage findOnSaleProducts(PageData pageData) {
        int page = pageData.getPage() == null ? 1 : pageData.getPage();
        int size = pageData.getSize() == null ? 8 : pageData.getSize();
        Page<Product> pageInfo = new Page<>(page, size);
        Page<Product> products = productMapper.findProducts(pageInfo, pageData.getParam());
        return new ResponseMessage(200, "商品列表", products);
    }

    @Override
    public ResponseMessage findOrder(String username, Double outTradeNo) {
        if (outTradeNo == null) {
            return new ResponseMessage(500, "缺少订单号");
        }
        // 同一个订单号下可能有多条明细（购物车合并结算），所以用 selectList
        List<Order> orders = orderMapper.selectList(new QueryWrapper<Order>()
                .eq("out_trade_no", outTradeNo)
                .eq("shopping_car_username", username));
        if (orders.isEmpty()) {
            return new ResponseMessage(500, "订单不存在");
        }
        Pay pay = payMapper.selectOne(new QueryWrapper<Pay>().eq("out_trade_no", outTradeNo));

        List<Map<String, Object>> items = new ArrayList<>();
        double totalAmount = 0;
        int totalCount = 0;
        for (Order order : orders) {
            Map<String, Object> item = new HashMap<>();
            item.put("productName", order.getProductName());
            item.put("productPrice", order.getProductPrice());
            item.put("productAmount", order.getProductAmount());
            item.put("subtotal", totalAmount(order));
            items.add(item);

            totalAmount += totalAmount(order);
            totalCount += Integer.parseInt(order.getProductAmount());
        }

        Map<String, Object> data = new HashMap<>();
        data.put("outTradeNo", orders.get(0).getOutTradeNo());
        data.put("createTime", orders.get(0).getCreateTime());
        data.put("items", items);
        data.put("totalAmount", BigDecimal.valueOf(totalAmount).setScale(2, RoundingMode.HALF_UP).doubleValue());
        data.put("totalCount", totalCount);
        data.put("paid", Objects.equals(1, orders.get(0).getOrderState()));
        data.put("orderState", orders.get(0).getOrderState() == null ? 0 : orders.get(0).getOrderState());
        data.put("tradeNo", pay == null ? null : pay.getTradeNo());
        return new ResponseMessage(200, "订单详情", data);
    }

    @Override
    @Transactional
    public ResponseMessage buy(String username, Integer productId, Integer amount) {
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请先登录");
        }
        if (productId == null) {
            return new ResponseMessage(500, "请选择商品");
        }
        if (amount == null || amount <= 0) {
            return new ResponseMessage(500, "购买数量不合法");
        }
        Product product = productMapper.selectById(productId);
        if (Objects.isNull(product) || !Objects.equals(0, product.getProductState())) {
            return new ResponseMessage(500, "商品不存在或已下架");
        }
        if (product.getStockQuantity() < amount) {
            return new ResponseMessage(500, "库存不足，当前仅剩 " + product.getStockQuantity() + " 件");
        }

        Order order = new Order();
        order.setOutTradeNo(generateUniqueOrderNo());
        order.setProductName(product.getProductName());
        order.setProductPrice(BigDecimal.valueOf(product.getProductPrice()).setScale(2, RoundingMode.HALF_UP));
        order.setShoppingCarUsername(username);
        order.setProductAmount(String.valueOf(amount));
        order.setCreateTime(now());
        order.setOrderState(0);
        try {
            orderMapper.insert(order);
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "下单失败");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("outTradeNo", order.getOutTradeNo());
        data.put("productName", order.getProductName());
        data.put("productPrice", order.getProductPrice());
        data.put("productAmount", order.getProductAmount());
        data.put("totalAmount", totalAmount(order));
        return new ResponseMessage(200, "下单成功", data);
    }

    @Override
    @Transactional
    public ResponseMessage pay(String username, Double outTradeNo) {
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请先登录");
        }
        if (outTradeNo == null) {
            return new ResponseMessage(500, "缺少订单号");
        }
        // 一个订单号可能对应多条明细（购物车合并结算）
        List<Order> orders = orderMapper.selectList(new QueryWrapper<Order>()
                .eq("out_trade_no", outTradeNo)
                .eq("shopping_car_username", username));
        if (orders.isEmpty()) {
            return new ResponseMessage(500, "订单不存在");
        }
        Pay exist = payMapper.selectOne(new QueryWrapper<Pay>().eq("out_trade_no", outTradeNo));
        if (Objects.nonNull(exist)) {
            return new ResponseMessage(500, "该订单已支付，请勿重复支付");
        }

        // 先整体校验：商品还在、订单未取消、数量合法，避免扣了一半才发现问题
        List<Product> products = new ArrayList<>();
        for (Order order : orders) {
            if (Objects.equals(2, order.getOrderState())) {
                return new ResponseMessage(500, "该订单已取消，无法支付");
            }
            int amount;
            try {
                amount = Integer.parseInt(order.getProductAmount());
            } catch (NumberFormatException e) {
                return new ResponseMessage(500, "订单数量异常");
            }
            Product product = productMapper.selectOne(new QueryWrapper<Product>()
                    .eq("product_name", order.getProductName()));
            if (Objects.isNull(product)) {
                return new ResponseMessage(500, "商品已不存在：" + order.getProductName());
            }
            if (product.getStockQuantity() < amount) {
                return new ResponseMessage(500, "「" + order.getProductName() + "」库存不足，仅剩 " + product.getStockQuantity() + " 件");
            }
            products.add(product);
        }

        // 再逐条原子扣减；任何一条扣失败，整笔交易回滚
        for (int i = 0; i < orders.size(); i++) {
            int amount = Integer.parseInt(orders.get(i).getProductAmount());
            if (productMapper.deductStock(products.get(i).getProductId(), amount) == 0) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return new ResponseMessage(500, "「" + orders.get(i).getProductName() + "」库存不足，支付失败");
            }
        }

        double totalAmount = 0;
        int totalCount = 0;
        for (Order order : orders) {
            totalAmount += totalAmount(order);
            totalCount += Integer.parseInt(order.getProductAmount());
        }

        Pay pay = new Pay();
        pay.setPayState(0);
        pay.setOutTradeNo(outTradeNo);
        pay.setTradeNo(generateUniqueTradeNo());
        pay.setProductName(orders.size() == 1
                ? orders.get(0).getProductName()
                : "多件商品（共 " + totalCount + " 件）");
        pay.setTotalAmount(BigDecimal.valueOf(totalAmount).setScale(2, RoundingMode.HALF_UP).doubleValue());
        pay.setUsername(username);
        pay.setCreateTime(now());
        try {
            payMapper.insert(pay);
        } catch (DuplicateKeyException e) {
            // pay.out_trade_no 上有唯一索引，并发重复支付会在这里被数据库拦下
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new ResponseMessage(500, "该订单已支付，请勿重复支付");
        } catch (Exception e) {
            System.out.println("error: " + e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new ResponseMessage(500, "支付失败");
        }

        // 支付成功：把该订单号下的所有明细标记为已支付
        // 用 UpdateWrapper 而不是实体更新，避免 outTradeNo 这类基本类型字段被当成 0 一起写回
        orderMapper.update(null, new UpdateWrapper<Order>()
                .eq("out_trade_no", outTradeNo)
                .set("order_state", 1));

        Map<String, Object> data = new HashMap<>();
        data.put("outTradeNo", pay.getOutTradeNo());
        data.put("tradeNo", pay.getTradeNo());
        data.put("totalAmount", pay.getTotalAmount());
        data.put("totalCount", totalCount);
        return new ResponseMessage(200, "支付成功", data);
    }

    @Override
    public ResponseMessage myOrders(String username, PageData pageData) {
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请先登录");
        }
        // 先按订单号聚合：购物车合并结算产生的多条明细，在前台算作一个订单
        List<Order> all = orderMapper.selectList(new QueryWrapper<Order>()
                .eq("shopping_car_username", username)
                .orderByDesc("create_time")
                .orderByDesc("order_id"));
        LinkedHashMap<Double, List<Order>> grouped = new LinkedHashMap<>();
        for (Order order : all) {
            grouped.computeIfAbsent(order.getOutTradeNo(), k -> new ArrayList<>()).add(order);
        }

        List<Double> orderNos = new ArrayList<>(grouped.keySet());

        int page = pageData.getPage() == null ? 1 : pageData.getPage();
        int size = pageData.getSize() == null ? 5 : pageData.getSize();
        int from = (page - 1) * size;
        int to = Math.min(from + size, orderNos.size());

        List<Map<String, Object>> records = new ArrayList<>();
        if (from < orderNos.size()) {
            for (Double no : orderNos.subList(from, to)) {
                List<Order> orders = grouped.get(no);
                double amount = 0;
                int count = 0;
                for (Order order : orders) {
                    amount += totalAmount(order);
                    count += Integer.parseInt(order.getProductAmount());
                }
                Map<String, Object> row = new HashMap<>();
                row.put("outTradeNo", no);
                row.put("productName", orders.size() == 1
                        ? orders.get(0).getProductName()
                        : orders.get(0).getProductName() + " 等 " + orders.size() + " 种商品");
                row.put("itemCount", count);
                row.put("totalAmount", BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).doubleValue());
                row.put("createTime", orders.get(0).getCreateTime());
                int state = orders.get(0).getOrderState() == null ? 0 : orders.get(0).getOrderState();
                row.put("orderState", state);
                row.put("paid", state == 1);
                records.add(row);
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", orderNos.size());
        return new ResponseMessage(200, "我的订单", data);
    }

    @Override
    public ResponseMessage findCart(String username) {
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请先登录");
        }
        List<Cart> records = cartMapper.selectList(new QueryWrapper<Cart>()
                .eq("user_name", username)
                .orderByDesc("cart_id"));

        double totalAmount = 0;
        int totalCount = 0;
        for (Cart cart : records) {
            totalAmount += cart.getProductPrice() * cart.getProductNum();
            totalCount += cart.getProductNum();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("totalAmount", BigDecimal.valueOf(totalAmount).setScale(2, RoundingMode.HALF_UP).doubleValue());
        data.put("totalCount", totalCount);
        return new ResponseMessage(200, "购物车列表", data);
    }

    @Override
    @Transactional
    public ResponseMessage addToCart(String username, Integer productId, Integer amount) {
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请先登录");
        }
        if (productId == null) {
            return new ResponseMessage(500, "请选择商品");
        }
        if (amount == null || amount <= 0) {
            return new ResponseMessage(500, "购买数量不合法");
        }
        Product product = productMapper.selectById(productId);
        if (Objects.isNull(product) || !Objects.equals(0, product.getProductState())) {
            return new ResponseMessage(500, "商品不存在或已下架");
        }

        // cart 表没有 product_id，按商品名关联（后台新增商品时已保证名称唯一）
        Cart exist = cartMapper.selectOne(new QueryWrapper<Cart>()
                .eq("user_name", username)
                .eq("product_name", product.getProductName()));
        int targetAmount = amount + (Objects.isNull(exist) ? 0 : exist.getProductNum());
        if (targetAmount > product.getStockQuantity()) {
            return new ResponseMessage(500, "库存不足，当前仅剩 " + product.getStockQuantity() + " 件");
        }

        try {
            if (Objects.isNull(exist)) {
                Cart cart = new Cart();
                cart.setUserName(username);
                cart.setProductName(product.getProductName());
                cart.setProductPrice(product.getProductPrice());
                cart.setProductNum(targetAmount);
                cart.setCreateTime(now());
                cartMapper.insert(cart);
            } else {
                exist.setProductNum(targetAmount);
                cartMapper.updateById(exist);
            }
            return new ResponseMessage(200, "已加入购物车");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "加入购物车失败");
        }
    }

    @Override
    public ResponseMessage updateCartAmount(String username, Integer cartId, Integer amount) {
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请先登录");
        }
        if (amount == null || amount <= 0) {
            return new ResponseMessage(500, "数量不合法");
        }
        Cart cart = cartMapper.selectById(cartId);
        if (Objects.isNull(cart) || !username.equals(cart.getUserName())) {
            return new ResponseMessage(500, "购物车中没有该商品");
        }
        Product product = productMapper.selectOne(new QueryWrapper<Product>()
                .eq("product_name", cart.getProductName()));
        if (Objects.isNull(product)) {
            return new ResponseMessage(500, "商品已不存在");
        }
        if (amount > product.getStockQuantity()) {
            return new ResponseMessage(500, "库存不足，当前仅剩 " + product.getStockQuantity() + " 件");
        }
        try {
            cart.setProductNum(amount);
            cartMapper.updateById(cart);
            return new ResponseMessage(200, "数量已更新");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "更新失败");
        }
    }

    @Override
    public ResponseMessage removeCart(String username, Integer cartId) {
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请先登录");
        }
        Cart cart = cartMapper.selectById(cartId);
        if (Objects.isNull(cart) || !username.equals(cart.getUserName())) {
            return new ResponseMessage(500, "购物车中没有该商品");
        }
        try {
            cartMapper.deleteById(cartId);
            return new ResponseMessage(200, "已移出购物车");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "移除失败");
        }
    }

    @Override
    @Transactional
    public ResponseMessage checkoutCart(String username, String cartIds) {
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请先登录");
        }
        if (StringUtils.isEmpty(cartIds)) {
            return new ResponseMessage(500, "请选择要结算的商品");
        }

        List<Integer> ids = new ArrayList<>();
        for (String id : cartIds.split(",")) {
            if (StringUtils.isEmpty(id.trim())) {
                continue;
            }
            try {
                ids.add(Integer.valueOf(id.trim()));
            } catch (NumberFormatException e) {
                return new ResponseMessage(500, "购物车参数不合法");
            }
        }
        if (ids.isEmpty()) {
            return new ResponseMessage(500, "请选择要结算的商品");
        }

        List<Cart> carts = cartMapper.selectList(new QueryWrapper<Cart>()
                .eq("user_name", username)
                .in("cart_id", ids));
        if (carts.isEmpty()) {
            return new ResponseMessage(500, "购物车中没有可结算的商品");
        }

        // 先整体校验，避免插了一半订单才发现库存不够
        for (Cart cart : carts) {
            Product product = productMapper.selectOne(new QueryWrapper<Product>()
                    .eq("product_name", cart.getProductName()));
            if (Objects.isNull(product)) {
                return new ResponseMessage(500, "商品已不存在：" + cart.getProductName());
            }
            if (product.getStockQuantity() < cart.getProductNum()) {
                return new ResponseMessage(500, "「" + cart.getProductName() + "」库存不足，仅剩 " + product.getStockQuantity() + " 件");
            }
        }

        // 合并结算：所有明细共用一个订单号，支付时一次付清
        double outTradeNo = generateUniqueOrderNo();
        double totalAmount = 0;
        int totalCount = 0;
        try {
            for (Cart cart : carts) {
                Order order = new Order();
                order.setOutTradeNo(outTradeNo);
                order.setProductName(cart.getProductName());
                order.setProductPrice(BigDecimal.valueOf(cart.getProductPrice()).setScale(2, RoundingMode.HALF_UP));
                order.setShoppingCarUsername(username);
                order.setProductAmount(String.valueOf(cart.getProductNum()));
                order.setCreateTime(now());
                order.setOrderState(0);
                orderMapper.insert(order);

                totalAmount += cart.getProductPrice() * cart.getProductNum();
                totalCount += cart.getProductNum();
            }
            for (Cart cart : carts) {
                cartMapper.deleteById(cart.getCartId());
            }
        } catch (Exception e) {
            System.out.println("error: " + e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new ResponseMessage(500, "结算失败");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("outTradeNo", outTradeNo);
        data.put("totalAmount", BigDecimal.valueOf(totalAmount).setScale(2, RoundingMode.HALF_UP).doubleValue());
        data.put("totalCount", totalCount);
        data.put("itemCount", carts.size());
        return new ResponseMessage(200, "已生成订单，请完成支付", data);
    }

    @Override
    @Transactional
    public ResponseMessage cancelOrder(String username, Double outTradeNo) {
        if (StringUtils.isEmpty(username)) {
            return new ResponseMessage(500, "请先登录");
        }
        if (outTradeNo == null) {
            return new ResponseMessage(500, "缺少订单号");
        }
        List<Order> orders = orderMapper.selectList(new QueryWrapper<Order>()
                .eq("out_trade_no", outTradeNo)
                .eq("shopping_car_username", username));
        if (orders.isEmpty()) {
            return new ResponseMessage(500, "订单不存在");
        }
        for (Order order : orders) {
            if (Objects.equals(1, order.getOrderState())) {
                return new ResponseMessage(500, "订单已支付，不能取消");
            }
            if (Objects.equals(2, order.getOrderState())) {
                return new ResponseMessage(500, "订单已取消，请勿重复操作");
            }
        }

        // 下单阶段并没有扣库存，所以取消时也不需要归还库存
        orderMapper.update(null, new UpdateWrapper<Order>()
                .eq("out_trade_no", outTradeNo)
                .eq("order_state", 0)
                .set("order_state", 2));
        return new ResponseMessage(200, "订单已取消");
    }

    /**
     * 定时关单：把超过 30 分钟仍未支付的订单自动置为已取消。
     * 下单阶段本来就没有扣库存，所以关单不需要归还库存。
     * fixedDelay 表示上一轮跑完后隔 60 秒再跑，避免任务堆积。
     */
    @Scheduled(fixedDelay = 60 * 1000)
    public void closeTimeoutOrders() {
        int closed = orderMapper.update(null, new UpdateWrapper<Order>()
                .eq("order_state", 0)
                .apply("create_time < date_sub(now(), interval 30 minute)")
                .set("order_state", 2));
        if (closed > 0) {
            System.out.println("超时关单：本轮自动取消 " + closed + " 笔待支付订单");
        }
    }

    // 订单总价 = 单价 × 数量
    private Double totalAmount(Order order) {
        int amount = Integer.parseInt(order.getProductAmount());
        return order.getProductPrice()
                .multiply(BigDecimal.valueOf(amount))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * 生成 15 位数字单号：13 位时间戳 + 2 位随机数。
     * 表里 out_trade_no / trade_no 都是 double，超过 15 位有效数字会丢精度，所以刻意控制在 15 位。
     */
    private Double generateNo() {
        String no = System.currentTimeMillis() + String.format("%02d", ThreadLocalRandom.current().nextInt(100));
        return Double.valueOf(no);
    }

    private Double generateUniqueOrderNo() {
        for (int i = 0; i < 5; i++) {
            Double no = generateNo();
            if (orderMapper.selectCount(new QueryWrapper<Order>().eq("out_trade_no", no)) == 0) {
                return no;
            }
        }
        return generateNo();
    }

    private Double generateUniqueTradeNo() {
        for (int i = 0; i < 5; i++) {
            Double no = generateNo();
            if (payMapper.selectCount(new QueryWrapper<Pay>().eq("trade_no", no)) == 0) {
                return no;
            }
        }
        return generateNo();
    }
}
