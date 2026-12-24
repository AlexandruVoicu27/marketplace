package ro.alexandru.marketplace.service.Auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ro.alexandru.marketplace.cache.CachedUser;
import ro.alexandru.marketplace.cache.UserCache;
import ro.alexandru.marketplace.exceptions.ForbiddenException;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserCache userCache;

    // the logged-in user: from memory if we've seen them, from the database otherwise
    public CachedUser get() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();   // username = email

        CachedUser user = userCache.findByEmail(email);   // a call to ANOTHER bean, so the cache works

        if (!user.enabled()) {
            throw new ForbiddenException("Account is blocked");
        }
        return user;
    }
}