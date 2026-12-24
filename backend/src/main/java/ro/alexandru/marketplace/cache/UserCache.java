package ro.alexandru.marketplace.cache;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import ro.alexandru.marketplace.entity.User.User;
import ro.alexandru.marketplace.exceptions.ForbiddenException;
import ro.alexandru.marketplace.repository.User.UserRepository;

@Component
@RequiredArgsConstructor
public class UserCache {

    private final UserRepository userRepository;

    // 1st call for an email: runs the query and remembers the answer
    // next calls: answer straight from memory, the method body doesn't run at all
    @Cacheable("users")
    public CachedUser findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ForbiddenException("User not found"));   // exceptions are never cached
        return CachedUser.from(user);
    }

    // forgets the user, so the next request reads them fresh from the database
    // call it after EVERY change to a user's role or enabled
    @CacheEvict("users")
    public void evict(String email) {
        // empty on purpose: @CacheEvict does the work
    }
}