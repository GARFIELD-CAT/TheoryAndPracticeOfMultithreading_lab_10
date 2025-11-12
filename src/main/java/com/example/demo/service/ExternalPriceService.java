package com.example.demo.service;

import com.example.demo.model.ProductPrice;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ExternalPriceService {
    private final Map<String, ProductPrice> prices = new HashMap<>();
    ExecutorService priceFetchExecutor = createPriceExecutor();

    public ExternalPriceService() {
        prices.put("PROD001", new ProductPrice("PROD001", 1200.50, "USD"));
        prices.put("PROD002", new ProductPrice("PROD002", 75.00, "USD"));
        prices.put("PROD003", new ProductPrice("PROD003", 25.99, "USD"));
        prices.put("PROD004", new ProductPrice("PROD004", 350.00, "USD"));
    }

    public CompletableFuture<ProductPrice> getProductPriceAsync(String productId) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println(Thread.currentThread().getName() + " Fetching price for: " + productId);
            try {
                // Имитация сетевой задержки
                TimeUnit.MILLISECONDS.sleep(700); // Небольшая разница с getProductInfoAsync
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
            ProductPrice price = prices.get(productId);
            if (price == null) {
                System.err.println(Thread.currentThread().getName() + " Price not found for: " + productId);
                return new ProductPrice(productId, 0.0, "N/A");
            }
            System.out.println(Thread.currentThread().getName() + " Fetched price for: " + productId);
            return price;
        }, priceFetchExecutor);
    }

    private ExecutorService createPriceExecutor() {
        return Executors.newFixedThreadPool(5, new ThreadFactory() {
            private final AtomicInteger counter = new AtomicInteger(1);

            @Override
            public Thread newThread(Runnable r) {
                return new Thread(r, "priceFetcher" + counter.getAndIncrement());
            }
        });
    }
}