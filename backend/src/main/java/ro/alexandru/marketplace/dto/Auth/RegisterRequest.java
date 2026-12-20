package ro.alexandru.marketplace.dto.Auth;

public record RegisterRequest(
        String email,
        String password,
        String fullName,
        boolean wantsToSell) {
}
