package com.example.demo.service;


import com.example.demo.model.ProductInfo;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ExternalProductService {
    private static final Logger logger = LoggerFactory.getLogger(ExternalProductService.class);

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
            logger.info("{} Fetching info for: {}", Thread.currentThread().getName(), productId);
            try {
                // Имитация сетевой задержки
                TimeUnit.MILLISECONDS.sleep(500 + (long) (Math.random() * 500));
                ProductInfo info = products.get(productId);

                if (info == null) {
                    logger.error("{} Product not found: {}", Thread.currentThread().getName(), productId);
                    return new ProductInfo(productId, "Unknown Product", "No description available.");
                }
                logger.info("{} Fetched info for: {}", Thread.currentThread().getName(), productId);

                return info;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            } catch (IllegalArgumentException e) {
                logger.warn("{} Got error {}", Thread.currentThread().getName(), e.getMessage());
                throw e;
            }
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

    @PreDestroy
    public void shutdown() {
        productFetchExecutor.shutdown();
    }
}