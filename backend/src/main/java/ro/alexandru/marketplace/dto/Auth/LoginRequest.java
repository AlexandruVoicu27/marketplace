package ro.alexandru.marketplace.dto.Auth;

public record LoginRequest(
        String email,
        String password
) {
}
