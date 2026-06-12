package com.luisandro.segurancacultura.repository;

import com.luisandro.segurancacultura.entity.Especialista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EspecialistaRepository extends JpaRepository<Especialista, UUID> {
    Optional<Especialista> findByEmail(String email);
    boolean existsByEmail(String email);
}