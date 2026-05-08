package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Category;
import com.ecommerce.onlineshopping.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public Result<List<Category>> getCategoryTree(@RequestParam(value = "lang", required = false) String lang) {
        return categoryService.getCategoryTree(lang);
    }
}
