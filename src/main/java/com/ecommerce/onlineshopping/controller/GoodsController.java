package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Product;
import com.ecommerce.onlineshopping.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    public Result<Map<String, Object>> getList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(defaultValue = "sales_desc") String sort,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Long shopId,
            @RequestParam(value = "lang", required = false) String lang) {
        
        return productService.getProductList(categoryId, keyword, page, size, sort, minPrice, maxPrice, shopId, lang);
    }

    @GetMapping("/detail/{id}")
    public Result<Product> getDetail(@PathVariable Long id, @RequestParam(value = "lang", required = false) String lang) {
        return productService.getProductDetail(id, lang);
    }
}
