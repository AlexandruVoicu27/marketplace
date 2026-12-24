package ro.alexandru.marketplace.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ro.alexandru.marketplace.entity.User.User;
import ro.alexandru.marketplace.repository.User.UserRepository;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())          // the BCrypt hash from the database
                .roles(user.getRole().name())          // ADMIN → authority "ROLE_ADMIN"
                .disabled(!user.isEnabled())           // blocked by the admin → can't log in
                .build();
    }
}