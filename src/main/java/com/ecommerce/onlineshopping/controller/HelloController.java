package com.ecommerce.onlineshopping.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello! 你的后端服务已经启动成功啦！<br> 接下来我们可以开始构建电商系统了。";
    }
}
