package com.mky.scsx.service;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mky.scsx.pojo.Product;
import com.mky.scsx.utils.PageData;
import com.mky.scsx.utils.ResponseMessage;

public interface ProductService extends IService<Product> {
    ResponseMessage addProduct(Product product);

    ResponseMessage findProductById(Integer productId);

    ResponseMessage updateProduct(Product product);

    ResponseMessage disabledProduct(Integer productId);

    ResponseMessage deleteProduct(Integer productId);

    ResponseMessage findProducts(PageData pageData);

    ResponseMessage enableProduct(Integer productId);

    ResponseMessage findBlackProductList(PageData pageData);
}
