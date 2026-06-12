package com.luisandro.segurancacultura.repository;

import com.luisandro.segurancacultura.entity.ProgressoUtilizador;
import com.luisandro.segurancacultura.entity.Utilizador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressoUtilizadorRepository extends JpaRepository<ProgressoUtilizador, Long> {
    Optional<ProgressoUtilizador> findByUtilizadorAndCategoria(Utilizador utilizador, String categoria);
    List<ProgressoUtilizador> findByUtilizadorOrderByDataAtualizacaoDesc(Utilizador utilizador);
}