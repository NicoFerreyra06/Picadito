package com.nicoferreyra.picadito.auth;

import jakarta.persistence.*;
import lombok.*;

import java.util.Locale;

@Entity
@Getter
@NoArgsConstructor(access =  AccessLevel.PROTECTED)
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String passwordHash;

    @Builder
    public User (String email, String name, String hash) {
        this.email = email.strip().toLowerCase(Locale.ROOT);
        this.name = name;
        this.passwordHash = hash;
    }
}
