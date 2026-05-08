package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Result<Map<String, Object>> getProductList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "sales_desc") String sort,
            @RequestParam(required = false) java.math.BigDecimal minPrice,
            @RequestParam(required = false) java.math.BigDecimal maxPrice,
            @RequestParam(required = false) Long shopId,
            @RequestParam(value = "lang", required = false) String lang) {
        return productService.getProductList(categoryId, keyword, page, size, sort, minPrice, maxPrice, shopId, lang);
    }

    @GetMapping("/{id}")
    public Result<Product> getProductDetail(@PathVariable Long id, @RequestParam(value = "lang", required = false) String lang) {
        return productService.getProductDetail(id, lang);
    }

    @GetMapping("/top")
    public Result<List<Product>> getTopSelling() {
        return productService.getTopSelling();
    }
}
