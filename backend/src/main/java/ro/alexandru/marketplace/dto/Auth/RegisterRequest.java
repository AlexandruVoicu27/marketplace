package ro.alexandru.marketplace.dto.Auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid")
        String email,

        @NotBlank(message = "You need to put in a password")
        @Size(min = 6, max = 72, message = "Password must have 6-72 characters")
        String password,

        @NotBlank(message = "Full name please!")
        @Size(max = 100, message ="You cannot have a name longer than 100 characters")
        String fullName,

        Boolean wantsToSell) {
}
