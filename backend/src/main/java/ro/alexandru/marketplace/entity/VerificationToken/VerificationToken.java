package ro.alexandru.marketplace.entity.VerificationToken;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ro.alexandru.marketplace.entity.User.User;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class VerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private LocalDateTime sentAt;

    @OneToOne(fetch = FetchType.LAZY, optional = false)   // one user -> one token
    @JoinColumn(name = "user_id", unique = true)
    private User user;
}