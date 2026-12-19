package ro.alexandru.marketplace.dto.Products;

import ro.alexandru.marketplace.entity.Category;

import java.math.BigDecimal;

public record ProductRequest(
        String name,
        String description,
        BigDecimal price,
        int stock,
        String imageUrl,
        Long categoryId) {
}
