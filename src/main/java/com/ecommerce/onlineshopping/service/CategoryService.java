package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.model.Category;
import com.ecommerce.onlineshopping.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public Result<List<Category>> getCategoryTree(String lang) {
        List<Category> all = categoryRepository.findAll();
        
        // Manual translation map for categories
        if (lang != null && !lang.startsWith("zh")) {
            all.forEach(c -> {
                String name = c.getName() != null ? c.getName().trim() : "";
                if ("en-US".equalsIgnoreCase(lang)) {
                    if ("电子产品".equals(name)) c.setName("Electronics");
                    else if ("时尚服饰".equals(name)) c.setName("Fashion");
                    else if ("家居生活".equals(name)) c.setName("Home & Living");
                    else if ("美妆护肤".equals(name)) c.setName("Beauty");
                    else if ("食品饮料".equals(name)) c.setName("Food & Beverage");
                    else if ("Phones".equals(name)) c.setName("Mobile Phones");
                    else if ("Laptops".equals(name)) c.setName("Laptops");
                    else if ("Men's Wear".equals(name)) c.setName("Men's Clothing");
                    else if ("Women's Wear".equals(name)) c.setName("Women's Clothing");
                } else if ("ja-JP".equalsIgnoreCase(lang)) {
                    if ("电子产品".equals(name)) c.setName("電子製品");
                    else if ("时尚服饰".equals(name)) c.setName("ファッション");
                    else if ("家居生活".equals(name)) c.setName("ホーム＆ライフ");
                    else if ("美妆护肤".equals(name)) c.setName("美容・スキンケア");
                    else if ("食品饮料".equals(name)) c.setName("食品・飲料");
                    else if ("Phones".equals(name)) c.setName("携帯電話");
                    else if ("Laptops".equals(name)) c.setName("ノートパソコン");
                    else if ("Men's Wear".equals(name)) c.setName("メンズファッション");
                    else if ("Women's Wear".equals(name)) c.setName("レディースファッション");
                } else if ("ko-KR".equalsIgnoreCase(lang)) {
                    if ("电子产品".equals(name)) c.setName("전자 제품");
                    else if ("时尚服饰".equals(name)) c.setName("패션 의류");
                    else if ("家居生活".equals(name)) c.setName("홈 & 라이프");
                    else if ("美妆护肤".equals(name)) c.setName("뷰티 & 스킨케어");
                    else if ("食品饮料".equals(name)) c.setName("식품 & 음료");
                    else if ("Phones".equals(name)) c.setName("휴대폰");
                    else if ("Laptops".equals(name)) c.setName("노트북");
                    else if ("Men's Wear".equals(name)) c.setName("남성 의류");
                    else if ("Women's Wear".equals(name)) c.setName("여성 의류");
                } else if ("ms-MY".equalsIgnoreCase(lang)) {
                    if ("电子产品".equals(name)) c.setName("Elektronik");
                    else if ("时尚服饰".equals(name)) c.setName("Fesyen");
                    else if ("家居生活".equals(name)) c.setName("Rumah & Kehidupan");
                    else if ("美妆护肤".equals(name)) c.setName("Kecantikan");
                    else if ("食品饮料".equals(name)) c.setName("Makanan & Minuman");
                    else if ("Phones".equals(name)) c.setName("Telefon Bimbit");
                    else if ("Laptops".equals(name)) c.setName("Komputer Riba");
                    else if ("Men's Wear".equals(name)) c.setName("Pakaian Lelaki");
                    else if ("Women's Wear".equals(name)) c.setName("Pakaian Wanita");
                } else if ("zh-TW".equalsIgnoreCase(lang)) {
                    if ("电子产品".equals(name)) c.setName("電子產品");
                    else if ("时尚服饰".equals(name)) c.setName("時尚服飾");
                    else if ("家居生活".equals(name)) c.setName("家居生活");
                    else if ("美妆护肤".equals(name)) c.setName("美妝護膚");
                    else if ("食品饮料".equals(name)) c.setName("食品飲料");
                }
                // Add more languages as needed...
            });
        }
        
        // Build tree
        Map<Long, Category> map = new HashMap<>();
        List<Category> roots = new ArrayList<>();
        
        for (Category c : all) {
            map.put(c.getId(), c);
        }
        
        for (Category c : all) {
            if (c.getParentId() == null || c.getParentId() == 0) {
                roots.add(c);
            } else {
                Category p = map.get(c.getParentId());
                if (p != null) {
                    if (p.getChildren() == null) p.setChildren(new ArrayList<>());
                    p.getChildren().add(c);
                }
            }
        }
        
        return Result.success(roots);
    }

    public Result<Category> saveCategory(Category category) {
        if (category == null) {
            return Result.error("分类不能为空");
        }
        return Result.success(categoryRepository.save(category));
    }
}
