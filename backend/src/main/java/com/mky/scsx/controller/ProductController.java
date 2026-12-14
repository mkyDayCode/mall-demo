package com.mky.scsx.controller;

import com.mky.scsx.pojo.Product;
import com.mky.scsx.service.ProductService;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Resource
    private ProductService productService;

    // 通过 product_id 查找对应的 product
    @GetMapping("/findProductById/{productId}")
    public ResponseMessage findProductById(@PathVariable Integer productId) {
        return productService.findProductById(productId);
    }


    // 通过 id 增加一个product
    @PostMapping("/addProduct")
    public ResponseMessage addProduct(@RequestBody Product product) {
        return productService.addProduct(product);
    }

    // 修改商品信息
    @PutMapping("/updateProduct")
    public ResponseMessage updateProduct(@RequestBody Product product) {
        return productService.updateProduct(product);
    }

    // 删除商品
    @DeleteMapping("/deleteProduct/{productId}")
    public ResponseMessage deleteProduct(@PathVariable Integer productId) {
        return productService.deleteProduct(productId);
    }

    //逻辑删除商品
    @DeleteMapping("/disabledProduct/{productId}")
    public ResponseMessage disabledProduct(@PathVariable Integer productId) {
        return productService.disabledProduct(productId);
    }

    @GetMapping("/findProducts")
    public ResponseMessage findProducts(PageData pageData) {
        return productService.findProducts(pageData);
    }

    //逻辑增加商品
    @GetMapping("/enableProduct/{productId}")
    public ResponseMessage enableProduct(@PathVariable Integer productId) {
        return productService.enableProduct(productId);
    }

    // 查找 product_state = 1 的所有商品
    @GetMapping("/findBlackProductList")
    public ResponseMessage findBlackProductList(PageData pageData) {
        return productService.findBlackProductList(pageData);
    }
}
