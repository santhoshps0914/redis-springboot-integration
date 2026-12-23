package com.example.productmanagement.service;

import com.example.productmanagement.dto.ProductRequest;
import com.example.productmanagement.dto.ProductResponse;
import com.example.productmanagement.entity.Product;
import com.example.productmanagement.exception.DuplicateResourceException;
import com.example.productmanagement.exception.ResourceNotFoundException;
import com.example.productmanagement.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ProductService {
    private final ProductRepository repository;
    private static final Set<String> PATCH_FIELDS = Set.of("sku", "name", "description", "price", "quantity", "category");

    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {
        log.info("<<< Retrieve all products");
        simulateSlowCall();
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    private void simulateSlowCall() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "#id")
    public ProductResponse getById(UUID id) {
        simulateSlowCall();
        log.info("<<< Retrieve product from Database with id {} : ",id);
        return toResponse(findProduct(id));
    }

    public ProductResponse create(ProductRequest request) {
        log.info("creating product with request {} ",request);
        if (repository.existsBySkuIgnoreCase(request.sku()))
            throw new DuplicateResourceException("SKU already exists: " + request.sku());
        Product product = new Product();
        apply(product, request);
        return toResponse(repository.save(product));
    }

    @CachePut(value = "products", key = "#id")
    public ProductResponse replace(UUID id, ProductRequest request) {
        log.info("replacing product with id {} ",id);
        Product product = findProduct(id);
        if (!product.getSku().equalsIgnoreCase(request.sku()) && repository.existsBySkuIgnoreCase(request.sku()))
            throw new DuplicateResourceException("SKU already exists: " + request.sku());
        apply(product, request);
        return toResponse(repository.save(product));
    }

    @CachePut(value = "products", key = "#id")
    public ProductResponse patch(UUID id, Map<String, Object> changes) {
        log.info("updating product with changes : {} {}",id,changes);
        Product product = findProduct(id);
        for (String key : changes.keySet())
            if (!PATCH_FIELDS.contains(key)) throw new IllegalArgumentException("Unsupported field: " + key);
        changes.forEach((key, value) -> {
            switch (key) {
                case "sku" -> {
                    String v = stringValue(key, value);
                    if (!product.getSku().equalsIgnoreCase(v) && repository.existsBySkuIgnoreCase(v))
                        throw new DuplicateResourceException("SKU already exists: " + v);
                    product.setSku(v);
                }
                case "name" -> product.setName(stringValue(key, value));
                case "description" -> product.setDescription(value == null ? null : stringValue(key, value));
                case "price" -> {
                    BigDecimal v = decimalValue(key, value);
                    if (v.compareTo(BigDecimal.ZERO) <= 0 || v.scale() > 2)
                        throw new IllegalArgumentException("price must be positive and have at most 2 decimal places");
                    product.setPrice(v);
                }
                case "quantity" -> {
                    int v = integerValue(key, value);
                    if (v < 0) throw new IllegalArgumentException("quantity cannot be negative");
                    product.setQuantity(v);
                }
                case "category" -> product.setCategory(value == null ? null : stringValue(key, value));
                default -> throw new IllegalArgumentException("Unsupported field: " + key);
            }
        });
        validateText(product.getSku(), "sku", 40);
        validateText(product.getName(), "name", 150);
        if (product.getDescription() != null) validateText(product.getDescription(), "description", 2000);
        if (product.getCategory() != null) validateText(product.getCategory(), "category", 80);
        return toResponse(repository.save(product));
    }

    @CacheEvict(value = "products", key = "#id")
    public void delete(UUID id) {
        log.info("Deleting product with id: {} ",id);
        repository.delete(findProduct(id));
    }

    private Product findProduct(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    private void apply(Product p, ProductRequest r) {
        p.setSku(r.sku());
        p.setName(r.name());
        p.setDescription(r.description());
        p.setPrice(r.price());
        p.setQuantity(r.quantity());
        p.setCategory(r.category());
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getDescription(), p.getPrice(), p.getQuantity(), p.getCategory(), p.getCreatedAt(), p.getUpdatedAt());
    }

    private String stringValue(String key, Object value) {
        if (!(value instanceof String s) || s.isBlank())
            throw new IllegalArgumentException(key + " must be a non-empty string");
        return s;
    }

    private BigDecimal decimalValue(String key, Object value) {
        try {
            return new BigDecimal(value.toString());
        } catch (Exception e) {
            throw new IllegalArgumentException(key + " must be a number");
        }
    }

    private int integerValue(String key, Object value) {
        try {
            return new BigDecimal(value.toString()).intValueExact();
        } catch (Exception e) {
            throw new IllegalArgumentException(key + " must be an integer");
        }
    }

    private void validateText(String value, String key, int max) {
        if (value == null || value.isBlank() || value.length() > max)
            throw new IllegalArgumentException(key + " must be non-blank and at most " + max + " characters");
    }
}
