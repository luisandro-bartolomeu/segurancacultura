package com.luisandro.segurancacultura.repository;

import com.luisandro.segurancacultura.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByUser_Id(UUID userId);
    Optional<RefreshToken> findByUser_Id(UUID userId);
}
