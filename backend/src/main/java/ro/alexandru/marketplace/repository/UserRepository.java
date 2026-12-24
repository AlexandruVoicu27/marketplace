package ro.alexandru.marketplace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.Role;
import ro.alexandru.marketplace.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findBySellerRequestTrue();
    List<User> findAllByOrderByCreatedAtDesc();
    long countBySellerRequestTrue();
    long countByRole(Role role);
}
