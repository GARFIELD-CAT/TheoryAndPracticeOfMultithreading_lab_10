package com.example.demo.service;

import com.example.demo.model.FinalResult;
import com.example.demo.model.ProductInfo;
import com.example.demo.model.ProductPrice;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ProductDataService {
    private static final Logger logger = LoggerFactory.getLogger(ProductDataService.class);
    private final ExternalProductService externalProductService;
    private final ExternalPriceService externalPriceService;
    ExecutorService productDataExecutor = createProductDataExecutor();

    @Autowired
    public ProductDataService(ExternalProductService externalProductService, ExternalPriceService externalPriceService) {
        this.externalProductService = externalProductService;
        this.externalPriceService = externalPriceService;
    }

    public List<FinalResult> fetchAllDataAsync(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<CompletableFuture<FinalResult>> finalResultsFutures = ids.stream()
                .map(this::fetchSingleProductData)
                .toList();

        return finalResultsFutures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .toList();
    }

    private CompletableFuture<FinalResult> fetchSingleProductData(String productId) {
        CompletableFuture<ProductInfo> productInfoFuture = externalProductService.getProductInfoAsync(productId);
        CompletableFuture<ProductPrice> productPriceFuture = externalPriceService.getProductPriceAsync(productId);

        return productInfoFuture.thenCombine(productPriceFuture, (productInfo, productPrice) -> {
            logger.info("{} Combining data for: {}", Thread.currentThread().getName(), productId);

            return new FinalResult(
                    productId,
                    productInfo.name(),
                    productPrice.price(),
                    productPrice.currency()
            );
        }).exceptionally(ex -> {
            logger.error("Ошибка при получении цены для продукта {}, message={}",
                    productId,
                    ex.getMessage());

            return null;
        });
    }


    private ExecutorService createProductDataExecutor() {
        return Executors.newFixedThreadPool(5, new ThreadFactory() {
            private final AtomicInteger counter = new AtomicInteger(1);

            @Override
            public Thread newThread(Runnable r) {
                return new Thread(r, "productData" + counter.getAndIncrement());
            }
        });
    }


    @PreDestroy
    public void shutdown() {
        productDataExecutor.shutdown();
    }
}