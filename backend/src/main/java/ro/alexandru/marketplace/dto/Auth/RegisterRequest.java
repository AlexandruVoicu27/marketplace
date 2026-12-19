package ro.alexandru.marketplace.dto.Auth;

import ro.alexandru.marketplace.entity.Role;

public record RegisterRequest(
        String email,
        String password,
        String fullName,
        boolean wantsToSell) {
}
