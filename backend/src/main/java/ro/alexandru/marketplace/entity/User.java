package ro.alexandru.marketplace.entity;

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
}
