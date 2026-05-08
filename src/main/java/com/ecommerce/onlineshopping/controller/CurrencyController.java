package com.ecommerce.onlineshopping.controller;

import com.ecommerce.onlineshopping.common.Result;
import com.ecommerce.onlineshopping.service.CurrencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/currency")
public class CurrencyController {

    @Autowired
    private CurrencyService currencyService;

    @GetMapping("/rates")
    public Result<Map<String, Double>> getExchangeRates() {
        return currencyService.getExchangeRates();
    }
}
