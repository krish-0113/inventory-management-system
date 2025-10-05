package com.inventory.management.system.service;

import com.inventory.management.system.dto.ProductRequest;
import com.inventory.management.system.dto.ProductResponse;
import java.util.List;

public interface ProductService {
    ProductResponse createProduct(ProductRequest request);
    ProductResponse getProduct(Long id);
    List<ProductResponse> getAllProducts();
    ProductResponse updateProduct(Long id, ProductRequest request);
    void deleteProduct(Long id);

    ProductResponse increaseStock(Long id, int amount);
    ProductResponse decreaseStock(Long id, int amount);

    List<ProductResponse> getLowStockProducts();
}
