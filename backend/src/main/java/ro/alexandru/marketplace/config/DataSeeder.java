package ro.alexandru.marketplace.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.alexandru.marketplace.entity.User.Role;
import ro.alexandru.marketplace.entity.User.User;
import ro.alexandru.marketplace.repository.User.UserRepository;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Value("${app.admin.password}")     // reads ADMIN_PASSWORD through application.properties
    private String adminPassword;


    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.existsByEmail("admin@marketplace.ro")) {
            return;     // admin already exists, don't create it again
        }

        User admin = new User();
        admin.setEmail("admin@marketplace.ro");
        admin.setPassword(passwordEncoder.encode(adminPassword));   // stored hashed, never plain
        admin.setFullName("Administrator");
        admin.setRole(Role.ADMIN);
        admin.setEmailVerified(true);     // this address doesnt really exist
        userRepository.save(admin);
    }
}