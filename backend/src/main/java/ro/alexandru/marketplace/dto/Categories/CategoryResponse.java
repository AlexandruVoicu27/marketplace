package ro.alexandru.marketplace.dto.Categories;

import ro.alexandru.marketplace.entity.Category.Category;

public record CategoryResponse(
        Long id,
        String name,
        String description)

{
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }
}

