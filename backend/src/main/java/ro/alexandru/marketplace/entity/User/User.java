package ro.alexandru.marketplace.entity.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING) // stores "SELLER", not 1. Always use STRING.
    @Column(nullable = false)
    private Role role;

    private boolean sellerRequest=false;

    private boolean enabled = true;   //so that admin can block a user

    @CreationTimestamp
    private LocalDateTime createdAt;

    // default 1: the accounts that already exist count as confirmed, so they aren't locked out
    @org.hibernate.annotations.ColumnDefault("1")
    @Column(nullable = false)
    private boolean emailVerified = false;
}
