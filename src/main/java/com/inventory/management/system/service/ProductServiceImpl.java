package com.inventory.management.system.service;

import com.inventory.management.system.dto.ProductRequest;
import com.inventory.management.system.dto.ProductResponse;
import com.inventory.management.system.entity.Product;
import com.inventory.management.system.exception.*;
import com.inventory.management.system.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repo;

    public ProductServiceImpl(ProductRepository repo) {
        this.repo = repo;
    }

    // ✅ createProduct
    @Override
    public ProductResponse createProduct(ProductRequest request) {
        Product p = new Product();
        p.setName(request.getName());
        p.setDescription(request.getDescription());
        p.setStockQuantity(request.getStockQuantity() == null ? 0 : request.getStockQuantity());
        p.setLowStockThreshold(request.getLowStockThreshold() == null ? 5 : request.getLowStockThreshold());

        Product saved = repo.save(p);

        return toResponse(saved);
    }

    // ✅ get single product
    @Override
    public ProductResponse getProduct(Long id) {
        Product p = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toResponse(p);
    }

    // ✅ get all products
    @Override
    public List<ProductResponse> getAllProducts() {
        return repo.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ✅ update product
    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product p = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (request.getStockQuantity() != null && request.getStockQuantity() < 0) {
            throw new BadRequestException("stockQuantity cannot be negative");
        }

        if (request.getName() != null) p.setName(request.getName());
        if (request.getDescription() != null) p.setDescription(request.getDescription());
        if (request.getStockQuantity() != null) p.setStockQuantity(request.getStockQuantity());
        if (request.getLowStockThreshold() != null) p.setLowStockThreshold(request.getLowStockThreshold());

        Product updated = repo.save(p);
        return toResponse(updated);
    }

    // ✅ delete product
    @Override
    public void deleteProduct(Long id) {
        if (!repo.existsById(id))
            throw new ResourceNotFoundException("Product not found with id: " + id);
        repo.deleteById(id);
    }

    // ✅ increase stock
    @Override
    @Transactional
    public ProductResponse increaseStock(Long id, int amount) {
        if (amount <= 0)
            throw new BadRequestException("amount must be positive");

        Product p = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        p.setStockQuantity(p.getStockQuantity() + amount);
        return toResponse(repo.save(p));
    }

    // ✅ decrease stock
    @Override
    @Transactional
    public ProductResponse decreaseStock(Long id, int amount) {
        if (amount <= 0)
            throw new BadRequestException("amount must be positive");

        Product p = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (p.getStockQuantity() < amount) {
            throw new InsufficientStockException(
                    "Insufficient stock: current=" + p.getStockQuantity() + ", requested=" + amount);
        }

        p.setStockQuantity(p.getStockQuantity() - amount);
        return toResponse(repo.save(p));
    }

    // ✅ get low stock
    @Override
    public List<ProductResponse> getLowStockProducts() {
        return repo.findAll().stream()
                .filter(p -> p.getStockQuantity() < p.getLowStockThreshold())
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // 🔸 Helper method for conversion (instead of Mapper)
    private ProductResponse toResponse(Product p) {
        ProductResponse r = new ProductResponse();
        r.setId(p.getId());
        r.setName(p.getName());
        r.setDescription(p.getDescription());
        r.setStockQuantity(p.getStockQuantity());
        r.setLowStockThreshold(p.getLowStockThreshold());
        return r;
    }
}
