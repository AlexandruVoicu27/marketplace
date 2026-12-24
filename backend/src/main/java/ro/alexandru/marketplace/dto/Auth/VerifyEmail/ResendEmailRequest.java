package ro.alexandru.marketplace.dto.Auth.VerifyEmail;

import jakarta.validation.constraints.NotBlank;

public record ResendEmailRequest(@NotBlank(message = "Email is required") String email) {}