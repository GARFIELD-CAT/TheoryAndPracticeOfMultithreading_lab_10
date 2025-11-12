package com.example.demo.service;

import com.example.demo.model.ProductPrice;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static java.lang.Thread.currentThread;

@Service
public class ExternalPriceService {
    private static final Logger logger = LoggerFactory.getLogger(ExternalPriceService.class);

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
            logger.info("{} Fetching price for: {}", currentThread().getName(), productId);
            try {
                // Имитация сетевой задержки
                TimeUnit.MILLISECONDS.sleep(700 + (long) (Math.random() * 600));
                ProductPrice price = prices.get(productId);

                if ("PROD003".equals(productId)) {
                    throw new ClassCastException("Invalid data type received for product ID: " + productId);
                }

                if (price == null) {
                    logger.error("{} Price not found for: {}", currentThread().getName(), productId);
                    return new ProductPrice(productId, 0.0, "N/A");
                }
                logger.info("{} Fetched price for: {}", currentThread().getName(), productId);
                return price;
            } catch (InterruptedException e) {
                currentThread().interrupt();
                throw new RuntimeException(e);
            } catch (ClassCastException e) {
                logger.warn("{} Got error {}", currentThread().getName(), e.getMessage());
                throw e;
            }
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

    @PreDestroy
    public void shutdown() {
        priceFetchExecutor.shutdown();
    }
}