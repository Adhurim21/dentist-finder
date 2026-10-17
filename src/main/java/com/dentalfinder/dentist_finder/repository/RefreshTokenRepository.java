package com.dentalfinder.dentist_finder.repository;

import com.dentalfinder.dentist_finder.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    void deleteByToken(String token);

    void deleteByEmail(String email);

    void deleteByEmailAndRole(String email, String role);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.email = :newEmail WHERE r.email = :oldEmail AND r.role = :role")
    void updateEmail(@Param("oldEmail") String oldEmail, @Param("newEmail") String newEmail, @Param("role") String role);

}