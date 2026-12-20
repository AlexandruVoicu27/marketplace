package ro.alexandru.marketplace.dto.Products;

import java.math.BigDecimal;

public record ProductRequest(
        String name,
        String description,
        BigDecimal price,
        int stock,
        String imageUrl,
        Long categoryId) {
}
