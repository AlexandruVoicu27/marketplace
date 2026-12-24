package ro.alexandru.marketplace.dto.Auth;

import ro.alexandru.marketplace.entity.User.Role;
import ro.alexandru.marketplace.entity.User.User;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        Role role,
        boolean sellerRequested
) {
    public static UserResponse from(User user)
    {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.isSellerRequest()
        );
    }
}
