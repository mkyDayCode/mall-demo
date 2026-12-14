package com.mky.scsx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mky.scsx.mapper.ProductMapper;
import com.mky.scsx.pojo.Product;
import com.mky.scsx.pojo.User;
import com.mky.scsx.service.ProductService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ProductOptions;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Resource
    private ProductMapper productMapper;

    @Override
    public ResponseMessage addProduct(Product product) {
        String productName = product.getProductName();
//        double productPrice = product.getProductPrice();
//        double ratingScore = product.getRatingScore();
//        Integer stockQuantity = product.getStockQuantity();
        if (!ProductOptions.testProductInputLegal(product)) {
            return new ResponseMessage(500, "输入不合法");
        }
//        if (StringUtils.isEmpty(productName)) {
//            return new ResponseMessage(500, "商品名称不能为空");
//        }
//        if (productPrice <= 0) {
//            return new ResponseMessage(500, "商品价格不能小于等于0");
//        }
//        if (ratingScore < 0) {
//            return new ResponseMessage(500, "商品评分不能小于0");
//        }
//        if (stockQuantity < 0 ) {
//            return new ResponseMessage(500, "stockQuantity 不能小于0");
//        }
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("product_name", productName);

        List<Product> products = productMapper.selectList(queryWrapper);

        if (products.size() > 0) {
            return new ResponseMessage(500, "商品名称已存在");
        }

        try {
            productMapper.insert(product);
            return new ResponseMessage(200, "添加成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "添加商品失败");
        }
    }

    @Override
    public ResponseMessage findProductById(Integer productId) {
        Product product = productMapper.selectById(productId);

        if (product == null) {
            return new ResponseMessage(500, "商品不存在");
        }

        return new ResponseMessage(200, "查询成功", product);
    }

    @Override
    public ResponseMessage updateProduct(Product product) {
        Integer productId = product.getProductId();
        String productName = product.getProductName();
        double productPrice = product.getProductPrice();
        Integer stockQuantity = product.getStockQuantity();
        double ratingScore = product.getRatingScore();

        if (!ProductOptions.testProductInputLegal(product)) {
            return new ResponseMessage(500, "更改的值不合法");
        }
//        if (StringUtils.isEmpty(productName)) {
//            return new ResponseMessage(500, "商品名称不能为空");
//        }
//        if (productPrice <= 0) {
//            return new ResponseMessage(500, "商品价格不能小于0");
//        }
//        if (ratingScore < 0) {
//            return new ResponseMessage(500, "商品评分不能小于0");
//        }
//        if (stockQuantity < 0) {
//            return new ResponseMessage(500, "stockQuantity 不能小于0");
//        }
//        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
//        queryWrapper.eq("product_name", productName);
//
//        Product findProduct = productMapper.selectOne(queryWrapper);
        Product findProduct = productMapper.selectById(productId);
        if (Objects.isNull(findProduct)) {
            return new ResponseMessage(500, "商品不存在");
        }

        if (productName.equals(findProduct.getProductName()) && productPrice == findProduct.getProductPrice() && ratingScore == findProduct.getRatingScore() && stockQuantity.equals(findProduct.getStockQuantity())) {
            return new ResponseMessage(500, "商品信息未改变");
        }

        try {
            productMapper.updateProduct(productId, productName, productPrice, ratingScore, stockQuantity);
            return new ResponseMessage(200, "修改成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "修改失败");
        }
    }

    @Override
    public ResponseMessage disabledProduct(Integer productId) {
        try {
            productMapper.deleteById(productId);
            return new ResponseMessage(200, "删除成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "删除失败");
        }
    }

    @Override
    public ResponseMessage deleteProduct(Integer productId) {
        try {
            productMapper.deleteProduct(productId);
            return new ResponseMessage(200, "删除成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "删除失败");
        }
    }

    @Override
    public ResponseMessage findProducts(PageData pageData) {
        Integer page = pageData.getPage();
        Integer size = pageData.getSize();
        String param = pageData.getParam();

        Page<Product> pageInfo = new Page<>(page, size);
        Page<Product> products = productMapper.findProducts(pageInfo, param);

        return new ResponseMessage(200, "商品列表", products);
    }

    @Override
    public ResponseMessage enableProduct(Integer productId) {
        try {
            productMapper.enableProduct(productId);
            return new ResponseMessage(200, "启用成功");
        } catch (Exception e) {
            System.out.println("error: " + e);
            return new ResponseMessage(500, "启用错误");
        }
    }

    @Override
    public ResponseMessage findBlackProductList(PageData pageData) {
        Integer page = pageData.getPage();
        Integer size = pageData.getSize();
        String param = pageData.getParam();

        Page<Product> pageInfo = new Page<>(page, size);
        Page<User> products = productMapper.findBlackProductList(pageInfo, param);

        return new ResponseMessage(200, "商品黑名单", products);
    }
}
