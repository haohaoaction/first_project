package com.ecommerce.onlineshopping.service;

import com.ecommerce.onlineshopping.common.Result;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class CurrencyService {

    private final RestTemplate restTemplate;

    // Using a free API for demo purposes (e.g. exchangerate-api.com)
    // In production, this should be in application.yml
    private static final String API_URL = "https://api.exchangerate-api.com/v4/latest/CNY";

    // Cache rates to avoid hitting API limit
    private Map<String, Double> cachedRates = new HashMap<>();
    private long lastFetchTime = 0;
    private static final long CACHE_DURATION = 3600 * 1000; // 1 hour

    public CurrencyService() {
        this.restTemplate = new RestTemplate();
    }

    public Result<Map<String, Double>> getExchangeRates() {
        long now = System.currentTimeMillis();
        
        // Return cached rates if valid
        if (!cachedRates.isEmpty() && (now - lastFetchTime < CACHE_DURATION)) {
            return Result.success(cachedRates);
        }

        try {
            // Fetch from external API
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(API_URL, Map.class);
            if (response != null && response.containsKey("rates")) {
                @SuppressWarnings("unchecked")
                Map<String, Double> rates = (Map<String, Double>) response.get("rates");
                
                // Filter only supported currencies
                cachedRates.put("CNY", 1.0);
                cachedRates.put("USD", rates.getOrDefault("USD", 0.14));
                cachedRates.put("EUR", rates.getOrDefault("EUR", 0.13));
                cachedRates.put("JPY", rates.getOrDefault("JPY", 21.0));
                cachedRates.put("GBP", rates.getOrDefault("GBP", 0.11));
                cachedRates.put("HKD", rates.getOrDefault("HKD", 1.09));
                
                lastFetchTime = now;
                return Result.success(cachedRates);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to default static rates if API fails
            if (cachedRates.isEmpty()) {
                cachedRates.put("CNY", 1.0);
                cachedRates.put("USD", 0.138);
                cachedRates.put("EUR", 0.127);
                cachedRates.put("JPY", 20.5);
                cachedRates.put("GBP", 0.109);
                cachedRates.put("HKD", 1.08);
            }
        }
        
        return Result.success(cachedRates);
    }
}
