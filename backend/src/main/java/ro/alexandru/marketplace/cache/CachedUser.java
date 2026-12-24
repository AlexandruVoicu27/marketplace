package ro.alexandru.marketplace.cache;

import ro.alexandru.marketplace.entity.User.Role;
import ro.alexandru.marketplace.entity.User.User;

// the few facts about a user that every request needs; small, can't change, safe to keep in memory
public record CachedUser(
        Long id,
        String email,
        Role role,
        boolean enabled
) {
    public static CachedUser from(User user) {
        return new CachedUser(user.getId(), user.getEmail(), user.getRole(), user.isEnabled());
    }
}

//We are not caching the user entity itself cuz that belogns to the Hibernate session. And the fact that is a record and cannot be changed it s safer to share.