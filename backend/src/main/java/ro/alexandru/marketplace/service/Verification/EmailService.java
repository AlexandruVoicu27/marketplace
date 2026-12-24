package ro.alexandru.marketplace.service.Verification;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    @Value("${app.site-url}")
    private String siteUrl;

    public void sendVerification(String to, String name, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("Confirm your email");
        message.setText("Hello " + name + ",\n\n"
                + "Open this link to confirm your Marketplace account:\n"
                + siteUrl + "/verify-email?token=" + token + "\n\n"
                + "The link works for 24 hours. If you didn't create an account, ignore this email.");
        mailSender.send(message);
    }
}