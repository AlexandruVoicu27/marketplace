package ro.alexandru.marketplace.dto.Auth;

import ro.alexandru.marketplace.entity.Role;
import ro.alexandru.marketplace.entity.User;

import java.time.LocalDateTime;

// a user as the admin sees them (UserResponse + blocked or not + since when)
public record AdminUserResponse(
        Long id,
        String email,
        String fullName,
        Role role,
        boolean enabled,
        boolean sellerRequested,
        LocalDateTime createdAt
) {
    public static AdminUserResponse from(User user) {
        return new AdminUserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.isEnabled(),
                user.isSellerRequest(),
                user.getCreatedAt()
        );
    }
}
