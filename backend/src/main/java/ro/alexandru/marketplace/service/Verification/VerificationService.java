package ro.alexandru.marketplace.service.Verification;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.alexandru.marketplace.entity.User.User;
import ro.alexandru.marketplace.entity.VerificationToken.VerificationToken;
import ro.alexandru.marketplace.exceptions.BadRequestException;
import ro.alexandru.marketplace.repository.User.UserRepository;
import ro.alexandru.marketplace.repository.VerificationToken.VerificationTokenRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VerificationService {

    private final VerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    // a new link replaces the old one
    @Transactional
    public void sendLink(User user) {
        VerificationToken token = tokenRepository.findByUserId(user.getId())
                .orElseGet(VerificationToken::new);
        token.setUser(user);
        token.setToken(UUID.randomUUID().toString());     // random, can't be guessed
        token.setSentAt(LocalDateTime.now());
        tokenRepository.save(token);

        emailService.sendVerification(user.getEmail(), user.getFullName(), token.getToken());
    }

    @Transactional
    public void verify(String text) {
        VerificationToken token = tokenRepository.findByToken(text)
                .orElseThrow(() -> new BadRequestException("This link is not valid"));
        if (token.getSentAt().plusHours(24).isBefore(LocalDateTime.now())) {
            throw new BadRequestException("This link has expired, ask for a new one");
        }
        token.getUser().setEmailVerified(true);   //transaction saves it
    }

    // does nothing for an unknown or confirmed email, or if the last link is under a minute old
    @Transactional
    public void resend(String email) {
        userRepository.findByEmail(email.trim())
                .filter(user -> !user.isEmailVerified())
                .filter(this::canSendAgain)
                .ifPresent(this::sendLink);
    }

    private boolean canSendAgain(User user) {
        return tokenRepository.findByUserId(user.getId())
                .map(token -> token.getSentAt().isBefore(LocalDateTime.now().minusMinutes(1)))
                .orElse(true);
    }
}