package com.example.demo.controller;

import com.example.demo.model.FinalResult;
import com.example.demo.service.ProductDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductDataService productDataService;

    @Autowired
    public ProductController(ProductDataService productDataService) {
        this.productDataService = productDataService;
    }

    @PostMapping("/fetch")
    public ResponseEntity<List<FinalResult>> fetchAllProductData(
            @RequestBody List<String> ids) {
        System.out.println("Received request to fetch data for IDs: " + ids);

        List<FinalResult> results = productDataService.fetchAllDataAsync(ids);

        System.out.println("Finished fetching and combining data. Returning results.");
        return ResponseEntity.ok(results);
    }
}