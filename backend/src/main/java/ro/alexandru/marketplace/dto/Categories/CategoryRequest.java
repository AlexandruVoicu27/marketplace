package ro.alexandru.marketplace.dto.Categories;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest (
        @NotBlank(message = "Name is required")
        @Size(max=100, message = "Gotta be 100 tops")
        String name,

        @Size(max=255, message = "Description gotta be max 255 characters")
        String description
) {}