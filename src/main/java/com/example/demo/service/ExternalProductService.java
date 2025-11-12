package com.example.demo.service;


import com.example.demo.model.ProductInfo;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ExternalProductService {
    private final Map<String, ProductInfo> products = new HashMap<>();
    ExecutorService productFetchExecutor = createProductExecutor();

    public ExternalProductService() {
        products.put("PROD001", new ProductInfo("PROD001", "Laptop Pro X", "High performance laptop for professionals."));
        products.put("PROD002", new ProductInfo("PROD002", "Mechanical Keyboard", "Clicky keys for ultimate typing experience."));
        products.put("PROD003", new ProductInfo("PROD003", "Wireless Mouse", "Ergonomic design for comfort."));
        products.put("PROD004", new ProductInfo("PROD004", "4K Monitor", "Crisp visuals for your workspace."));
    }

    public CompletableFuture<ProductInfo> getProductInfoAsync(String productId) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println(Thread.currentThread().getName() + " Fetching info for: " + productId);
            try {
                // Имитация сетевой задержки
                TimeUnit.MILLISECONDS.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
            ProductInfo info = products.get(productId);
            if (info == null) {
                System.err.println(Thread.currentThread().getName() + " Product not found: " + productId);
                return new ProductInfo(productId, "Unknown Product", "No description available.");
            }
            System.out.println(Thread.currentThread().getName() + " Fetched info for: " + productId);
            return info;
        }, productFetchExecutor);
    }

    private ExecutorService createProductExecutor() {
        return Executors.newFixedThreadPool(5, new ThreadFactory() {
            private final AtomicInteger counter = new AtomicInteger(1);

            @Override
            public Thread newThread(Runnable r) {
                return new Thread(r, "productFetcher" + counter.getAndIncrement());
            }
        });
    }
}