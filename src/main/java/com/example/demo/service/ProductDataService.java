package com.example.demo.service;

import com.example.demo.model.FinalResult;
import com.example.demo.model.ProductInfo;
import com.example.demo.model.ProductPrice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class ProductDataService {

    private final ExternalProductService externalProductService;
    private final ExternalPriceService externalPriceService;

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

        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                finalResultsFutures.toArray(new CompletableFuture[0])
        );

        return finalResultsFutures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
    }

    private CompletableFuture<FinalResult> fetchSingleProductData(String productId) {
        CompletableFuture<ProductInfo> productInfoFuture = externalProductService.getProductInfoAsync(productId);
        CompletableFuture<ProductPrice> productPriceFuture = externalPriceService.getProductPriceAsync(productId);

        return productInfoFuture.thenCombine(productPriceFuture, (productInfo, productPrice) -> {
            System.out.println(Thread.currentThread().getName() + " Combining data for: " + productId);

            return new FinalResult(
                    productId,
                    productInfo.name(),
                    productPrice.price(),
                    productPrice.currency()
            );
        });
    }
}