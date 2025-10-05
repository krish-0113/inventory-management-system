package com.inventory.management.system.controller;

import com.inventory.management.system.dto.*;
import com.inventory.management.system.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse res = service.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Product created", res));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> get(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Product fetched", service.getProduct(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAll() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Products list", service.getAllProducts()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Product updated", service.updateProduct(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.deleteProduct(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Product deleted", null));
    }

    @PostMapping("/{id}/stock/increase")
    public ResponseEntity<ApiResponse<ProductResponse>> increaseStock(@PathVariable Long id, @RequestParam int amount) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Stock increased", service.increaseStock(id, amount)));
    }

    @PostMapping("/{id}/stock/decrease")
    public ResponseEntity<ApiResponse<ProductResponse>> decreaseStock(@PathVariable Long id, @RequestParam int amount) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Stock decreased", service.decreaseStock(id, amount)));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> lowStock() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Low stock products", service.getLowStockProducts()));
    }
}
