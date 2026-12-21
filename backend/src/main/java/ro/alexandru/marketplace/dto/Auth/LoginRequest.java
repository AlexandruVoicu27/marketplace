package ro.alexandru.marketplace.dto.Auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email is required!")
        @Email(message = "Email invalid")
        String email,
        @NotBlank(message = "Put in a password")
        String password
) {
}
