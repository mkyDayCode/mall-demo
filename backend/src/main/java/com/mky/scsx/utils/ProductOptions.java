package com.mky.scsx.utils;

import com.mky.scsx.pojo.Product;
import org.springframework.util.StringUtils;

@SuppressWarnings({"all"})
public class ProductOptions {

    public static boolean testProductInputLegal(Product product) {
        String productName = product.getProductName();
        double productPrice = product.getProductPrice();
        double ratingScore = product.getRatingScore();
        Integer stockQuantity = product.getStockQuantity();
        if (StringUtils.isEmpty(productName)) {
            return false;
        }
        if (productPrice < 0) {
            return false;
        }
        if (ratingScore < 0) {
            return false;
        }
        if (stockQuantity < 0 ) {
           return false;
        }

        return true;
    }

    public static Product updateProduct(
            Integer productId,
            String productName,
            double productPrice,
            double ratingScore,
            Integer stockQuantity) {
        Product product = new Product();
        product.setProductId(productId);
        product.setProductName(productName);
        product.setProductPrice(productPrice);
        product.setRatingScore(ratingScore);
        product.setStockQuantity(stockQuantity);
        return product;
    }
}
