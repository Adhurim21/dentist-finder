package com.dentalfinder.dentist_finder.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "refresh_token")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false,unique = true)
    private String token;


    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private Instant expiresAt;
}