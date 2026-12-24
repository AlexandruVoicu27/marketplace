package ro.alexandru.marketplace.repository.VerificationToken;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.alexandru.marketplace.entity.VerificationToken.VerificationToken;

import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByToken(String token);
    Optional<VerificationToken> findByUserId(Long userId);
}